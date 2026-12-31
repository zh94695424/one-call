"""Offline-testable CI inventory and fail-closed full-evidence policy."""

import argparse
from collections import Counter
from contextlib import contextmanager
from datetime import datetime, timezone
import hashlib
import io
import json
import os
from pathlib import Path
import re
import signal
import stat
import subprocess
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
import zipfile


UNIT_CLASSES = 192
UNIT_METHODS = 1652
TEST_METHOD = re.compile(r"@Test\s+(?:public\s+)?void\s+(\w+)\s*\(")
UNSUPPORTED_TEST = re.compile(
    r"@(?:[\w.]+\.)?(?:ParameterizedTest|RepeatedTest|TestFactory|TestTemplate|"
    r"Nested|Disabled\w*|Enabled\w*)\b"
)


class ValidationError(ValueError):
    pass


class LookupTimeout(ValidationError):
    pass


def source_inventory(source_root, expected_classes=UNIT_CLASSES, expected_methods=UNIT_METHODS,
                     expected_files=None):
    inventory = {}
    files = sorted(source_root.rglob("*.java"))
    for path in files:
        if path.name.endswith("IT.java"):
            continue
        source = path.read_text(encoding="utf-8")
        if UNSUPPORTED_TEST.search(source):
            raise ValidationError(f"unsupported/conditional tests: {path}")
        names = TEST_METHOD.findall(source)
        if len(re.findall(r"@(?:[\w.]+\.)?Test\b", source)) != len(names):
            raise ValidationError(f"unsupported @Test method convention: {path}")
        if not names:
            continue
        package = re.search(r"^package\s+([\w.]+)\s*;", source, re.MULTILINE)
        if not package or not re.search(r"\bclass\s+" + re.escape(path.stem) + r"\b", source):
            raise ValidationError(f"missing package or matching class: {path}")
        class_name = package.group(1) + "." + path.stem
        if path.relative_to(source_root).as_posix() != class_name.replace(".", "/") + ".java":
            raise ValidationError(f"source path/class mismatch: {path}")
        if class_name in inventory or len(names) != len(set(names)):
            raise ValidationError(f"duplicate source class/method: {class_name}")
        inventory[class_name] = set(names)
    method_count = sum(map(len, inventory.values()))
    if len(inventory) != expected_classes or method_count != expected_methods:
        raise ValidationError(
            f"source inventory: expected {expected_classes}/{expected_methods}, "
            f"got {len(inventory)}/{method_count}"
        )
    if expected_files is None and (expected_classes, expected_methods) == (UNIT_CLASSES, UNIT_METHODS):
        expected_files = 331
    if expected_files is not None and len(files) != expected_files:
        raise ValidationError(f"source file inventory: expected {expected_files}, got {len(files)}")
    return inventory


def validate_unit_reports(source_root, report_dir, started_ns,
                          expected_classes=UNIT_CLASSES, expected_methods=UNIT_METHODS):
    now_ns = time.time_ns()
    if not isinstance(started_ns, int) or not 0 < started_ns <= now_ns:
        raise ValidationError("missing/invalid current-run CI_UNIT_STARTED_NS")
    inventory = source_inventory(source_root, expected_classes, expected_methods)
    expected_files = {"TEST-" + class_name + ".xml" for class_name in inventory}
    files = sorted(report_dir.rglob("*.xml"))
    if report_dir.is_symlink() or {path.relative_to(report_dir).as_posix() for path in files} != expected_files:
        raise ValidationError("unexpected/missing test report filename")
    for path in files:
        if path.is_symlink() or not path.is_file() or not started_ns <= path.stat().st_mtime_ns <= now_ns:
            raise ValidationError(f"stale/ambiguous test report: {path.name}")
        try:
            report = ET.parse(path).getroot()
        except ET.ParseError as error:
            raise ValidationError(f"malformed test report: {path.name}") from error
        class_name = path.name.removeprefix("TEST-").removesuffix(".xml")
        if report.tag != "testsuite" or report.get("name") != class_name:
            raise ValidationError(f"test report class/root mismatch: {path.name}")
        names = inventory[class_name]
        expected_counts = {"tests": len(names), "failures": 0, "errors": 0, "skipped": 0}
        for field, expected in expected_counts.items():
            value = report.get(field, "")
            if not re.fullmatch(r"[0-9]+", value) or int(value) != expected:
                raise ValidationError(f"non-green/incorrect {field}: {class_name}")
        if any(element.tag in {"skipped", "failure", "error", "testsuite", "testsuites"}
               for element in report.iter() if element is not report):
            raise ValidationError(f"non-green/nested test report: {class_name}")
        cases = report.findall("testcase")
        if len(cases) != len(report.findall(".//testcase")):
            raise ValidationError(f"nested testcase: {class_name}")
        pairs = [(case.get("classname"), case.get("name")) for case in cases]
        expected_pairs = Counter((class_name, name) for name in names)
        if Counter(pairs) != expected_pairs:
            raise ValidationError(f"XML/source inventory mismatch: {class_name}")
    return len(inventory), sum(map(len, inventory.values()))


WORKFLOW = ".github/workflows/ci.yml"
PR_ACTIONS = {"opened", "reopened", "synchronize", "ready_for_review", "converted_to_draft"}
INVENTORY = {"unit_classes": 192, "unit_methods": 1652,
             "integration_classes": 77, "integration_methods": 1064}
OUTPUTS = {"full_required", "runtime_tree", "tested_sha", "reason",
           "origin_run", "origin_attempt", "origin_artifact"}


def require(condition, message):
    if not condition:
        raise ValidationError(message)


def positive_id(value):
    require(type(value) is int and value > 0, "invalid numeric ID")
    return value


def env_id(value):
    require(type(value) is str and re.fullmatch(r"[1-9][0-9]*", value), "invalid ID string")
    return positive_id(int(value))


def sha(value, length=40):
    require(type(value) is str and re.fullmatch(r"[0-9a-f]{" + str(length) + r"}", value)
            and value != "0" * length, "invalid SHA")
    return value


def clean_path(raw):
    path = raw.decode("utf-8", errors="strict")
    require(path and not path.startswith("/") and "\\" not in path
            and not any(ord(char) < 32 or 127 <= ord(char) <= 159 for char in path)
            and all(part not in {"", ".", ".."} for part in path.split("/")), "invalid Git path")
    return path


def is_evidence_doc(raw):
    path = clean_path(raw)
    return any(re.fullmatch(pattern, path) for pattern in (
        r"docs/gateflow/project-execution-control\.md",
        r"docs/reviews/[A-Za-z0-9_.-]+\.md",
        r"docs/gateflow/pa[0-9]+-[a-z0-9-]+-final-closeout\.md",
    ))


def parse_changes(raw):
    require(raw and raw.endswith(b"\0"), "empty/malformed docs diff")
    pieces = raw[:-1].split(b"\0")
    require(len(pieces) % 2 == 0, "malformed raw diff")
    paths = []
    for header, path in zip(pieces[::2], pieces[1::2]):
        match = re.fullmatch(rb":([0-7]{6}) ([0-7]{6}) ([0-9a-f]{40}) ([0-9a-f]{40}) ([AM])", header)
        require(match is not None and is_evidence_doc(path), "non-evidence change")
        old_mode, new_mode, old_oid, new_oid, status = match.groups()
        sha(new_oid.decode())
        require(new_mode == b"100644", "non-regular new doc")
        if status == b"A":
            require(old_mode == b"000000" and old_oid == b"0" * 40, "invalid addition")
        else:
            sha(old_oid.decode())
            require(old_mode == b"100644" and old_oid != new_oid, "invalid modification")
        require(path not in paths, "duplicate diff path")
        paths.append(path)
    return paths


class Git:
    def __init__(self, root=".", clock=time.monotonic, deadline=None):
        self.root = root
        self.clock = clock
        self.deadline = deadline

    def run(self, *arguments):
        remaining = 10 if self.deadline is None else min(10, self.deadline - self.clock())
        require(remaining > 0, "Git deadline")
        result = subprocess.run(["git", "-c", "core.abbrev=40", *arguments], cwd=self.root, stdout=subprocess.PIPE,
                                stderr=subprocess.PIPE, timeout=remaining, check=False)
        require(result.returncode == 0, "Git verification failed")
        return result.stdout

    def text(self, *arguments):
        return self.run(*arguments).decode("ascii").strip()


def runtime_identity(commit, git):
    raw = git.run("ls-tree", "-r", "-z", "--full-tree", sha(commit))
    require(not raw or raw.endswith(b"\0"), "malformed tree termination")
    digest = hashlib.sha256(b"pa48-runtime-v1\0")
    seen = set()
    for record in raw[:-1].split(b"\0") if raw else []:
        match = re.fullmatch(rb"(100644|100755|120000|160000) (blob|commit) ([0-9a-f]{40})\t(.+)", record)
        require(match is not None, "malformed tree record")
        mode, kind, oid, path = match.groups()
        sha(oid.decode())
        clean_path(path)
        require(path not in seen and ((mode == b"160000") == (kind == b"commit")), "invalid tree entry")
        seen.add(path)
        if mode == b"100644" and kind == b"blob" and is_evidence_doc(path):
            continue
        digest.update(record + b"\0")
    return digest.hexdigest()


def current_context(event, env, git):
    repository = event["repository"]
    repository_id = positive_id(repository["id"])
    require(repository_id == env_id(env["GITHUB_REPOSITORY_ID"])
            and repository["full_name"] == env["GITHUB_REPOSITORY"]
            and re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repository["full_name"]), "repository mismatch")
    tested = sha(env["GITHUB_SHA"])
    require(git.text("rev-parse", "HEAD") == tested, "checkout/event SHA mismatch")
    event_name = env["GITHUB_EVENT_NAME"]
    require(event_name in {"pull_request", "push", "workflow_dispatch"}, "unsupported event")
    context = {"schema": "pa48-full-v1", "repository_id": repository_id,
               "run_id": env_id(env["GITHUB_RUN_ID"]), "run_attempt": env_id(env["GITHUB_RUN_ATTEMPT"]),
               "job": "full-runtime", "workflow_path": WORKFLOW, "event": event_name,
               "action": None, "pr_number": None, "tested_sha": tested,
               "head_sha": None, "base_sha": None,
               "runtime_tree": runtime_identity(tested, git),
               "workflow_blob": sha(git.text("rev-parse", tested + ":" + WORKFLOW)),
               "inventory": dict(INVENTORY)}
    if event_name == "pull_request":
        request = event["pull_request"]
        context.update(action=event["action"], pr_number=positive_id(request["number"]),
                       head_sha=sha(request["head"]["sha"]), base_sha=sha(request["base"]["sha"]))
        require(context["action"] in PR_ACTIONS and event["number"] == context["pr_number"]
                and type(event["number"]) is int, "invalid PR action/number")
        positive_id(request["head"]["repo"]["id"])
        require(positive_id(request["base"]["repo"]["id"]) == repository_id, "base repository mismatch")
        header = git.run("cat-file", "-p", tested).split(b"\n\n", 1)[0]
        parents = [line.removeprefix(b"parent ").decode("ascii")
                   for line in header.split(b"\n") if line.startswith(b"parent ")]
        require(parents == [context["base_sha"], context["head_sha"]], "current merge parents mismatch")
    return context


def eligible_event(event, env):
    return (env.get("GITHUB_EVENT_NAME") == "pull_request" and event.get("action") == "synchronize"
            and type(event["repository"]["id"]) is int
            and event["pull_request"]["head"]["repo"]["id"] == event["repository"]["id"]
            and type(event["pull_request"]["head"]["repo"]["id"]) is int
            and event["pull_request"]["base"]["repo"]["id"] == event["repository"]["id"])


def strict_json(raw):
    def unique(pairs):
        result = {}
        for key, value in pairs:
            require(key not in result, "duplicate JSON key")
            result[key] = value
        return result
    return json.loads(raw.decode("utf-8"), object_pairs_hook=unique,
                      parse_constant=lambda value: require(False, "nonfinite JSON"))


def read_evidence(raw):
    require(len(raw) <= 65536, "oversized evidence download")
    with zipfile.ZipFile(io.BytesIO(raw)) as archive:
        entries = archive.infolist()
        require(len(entries) == 1, "extra/duplicate ZIP entries")
        entry = entries[0]
        mode = entry.external_attr >> 16
        require(entry.filename == "evidence.json" and entry.orig_filename == entry.filename and not entry.is_dir()
                and stat.S_IFMT(mode) in {0, stat.S_IFREG} and not entry.flag_bits & 1
                and entry.file_size <= 16384, "invalid evidence ZIP entry")
        with archive.open(entry) as stream:
            content = stream.read(16385)
        require(len(content) <= 16384, "oversized evidence JSON")
        return strict_json(content)


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, request, response, code, message, headers, new_url):
        return None


class ActionsAPI:
    def __init__(self, repository, token, clock=time.monotonic, deadline=None,
                 now=lambda: datetime.now(timezone.utc)):
        require(re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", repository), "invalid API repository")
        require(token, "missing API token")
        self.root = "https://api.github.com/repos/" + repository
        self.token = token
        self.clock = clock
        self.now = now
        self.deadline = clock() + 45 if deadline is None else deadline
        self.opener = urllib.request.build_opener(NoRedirect)

    def remaining(self):
        remaining = self.deadline - self.clock()
        require(remaining > 0, "Actions lookup deadline")
        return remaining

    def request(self, path, limit, download=False):
        require(path.startswith("/actions/") and ".." not in path, "invalid API path")
        url = self.root + path
        headers = {"Authorization": "Bearer " + self.token, "Accept": "application/vnd.github+json",
                   "X-GitHub-Api-Version": "2022-11-28"}
        try:
            response = self.opener.open(urllib.request.Request(url, headers=headers), timeout=self.remaining())
        except urllib.error.HTTPError as error:
            require(download and error.code == 302, "Actions API failure")
            location = error.headers.get("Location", "")
            parsed = urllib.parse.urlsplit(location)
            require(parsed.scheme == "https" and parsed.hostname and not parsed.username
                    and not parsed.password, "unsafe artifact redirect")
            response = self.opener.open(urllib.request.Request(location), timeout=self.remaining())
        with response:
            require(response.status == 200, "unexpected API status")
            if not download and not path.startswith("/actions/workflows/"):
                require(not response.headers.get("Link"), "truncated API response")
            raw = response.read(limit + 1)
        self.remaining()
        require(len(raw) <= limit, "oversized API response")
        return raw

    def get(self, path):
        return strict_json(self.request(path, 2 * 1024 * 1024))

    def download(self, artifact_id):
        return self.request(f"/actions/artifacts/{positive_id(artifact_id)}/zip", 65536, True)


def api_list(payload, field, limit, window=False):
    require(type(payload) is dict and type(payload.get(field)) is list, "invalid API list")
    count = payload.get("total_count")
    require(type(count) is int and count >= 0
            and len(payload[field]) == (min(count, limit) if window else count)
            and len(payload[field]) <= limit,
            "truncated/invalid API list")
    identifiers = [positive_id(item["id"]) for item in payload[field]]
    require(len(identifiers) == len(set(identifiers)), "duplicate API identities")
    return payload[field]


def bind_run(run, context, workflow_id, event, current=False):
    positive_id(run["id"])
    positive_id(run["run_attempt"])
    require(type(run["workflow_id"]) is int and run["workflow_id"] == workflow_id
            and positive_id(run["repository"]["id"]) == context["repository_id"]
            and run["path"] == WORKFLOW and run["event"] == context["event"], "run provenance mismatch")
    if not current:
        require(run["id"] < context["run_id"] and run["status"] == "completed"
                and run["conclusion"] == "success", "origin not older completed-success")
    else:
        require(run["id"] == context["run_id"] and run["run_attempt"] == context["run_attempt"],
                "current run/attempt mismatch")
        require(run["conclusion"] != "cancelled", "current workflow cancelled")
    if context["event"] == "pull_request":
        requests = run["pull_requests"]
        require(type(requests) is list and len(requests) == 1, "ambiguous PR association")
        request = requests[0]
        require(type(request["number"]) is int and request["number"] == context["pr_number"], "wrong PR")
        for side in ("head", "base"):
            expected_repo = event["pull_request"][side]["repo"]["id"] if current else context["repository_id"]
            require(positive_id(request[side]["repo"]["id"]) == expected_repo, "PR repository mismatch")
            sha(request[side]["sha"])
        require(positive_id(run["head_repository"]["id"]) == request["head"]["repo"]["id"]
                and run["head_sha"] == request["head"]["sha"]
                and request["base"]["sha"] == context["base_sha"], "run head/base mismatch")
        if current:
            require(request["head"]["sha"] == context["head_sha"], "current API head mismatch")
    else:
        require(run["head_sha"] == context["tested_sha"] and run["pull_requests"] == []
                and positive_id(run["head_repository"]["id"]) == context["repository_id"], "non-PR run mismatch")


def verify_record(record, context, run, reuse):
    require(type(record) is dict and set(record) == set(context), "unexpected evidence fields")
    for field in ("repository_id", "run_id", "run_attempt"):
        positive_id(record[field])
    for field in ("tested_sha", "workflow_blob"):
        sha(record[field])
    sha(record["runtime_tree"], 64)
    require(type(record["inventory"]) is dict and record["inventory"] == INVENTORY
            and all(type(value) is int for value in record["inventory"].values()), "inventory mismatch")
    for field in ("schema", "repository_id", "job", "workflow_path", "event", "workflow_blob", "base_sha", "pr_number"):
        require(type(record[field]) is type(context[field]) and record[field] == context[field], "record/context mismatch")
    require(record["run_id"] == run["id"] and record["run_attempt"] == run["run_attempt"], "record run mismatch")
    if record["event"] == "pull_request":
        positive_id(record["pr_number"])
        sha(record["head_sha"])
        sha(record["base_sha"])
        require(type(record["action"]) is str and record["action"] in PR_ACTIONS
                and record["head_sha"] == run["head_sha"]
                and record["tested_sha"] not in {record["head_sha"], record["base_sha"]},
                "record PR head/action/merge mismatch")
    else:
        require(record["action"] is None and record["head_sha"] is None, "non-PR record mismatch")
    if not reuse:
        require(record == context, "current evidence mismatch")
    return record


def eligible_origin(record, context, git):
    require(record["base_sha"] == context["base_sha"], "origin base changed")
    git.run("merge-base", "--is-ancestor", sha(record["head_sha"]), sha(context["head_sha"]))
    parse_changes(git.run("diff", "--raw", "-z", "--no-renames",
                          record["head_sha"] + ".." + context["head_sha"], "--"))
    require(context["runtime_tree"] == record["runtime_tree"], "runtime identity mismatch")


def verify_origin(api, context, event, git, workflow_id, run_id, attempt, artifact_id=None, reuse=True,
                  discovered=None):
    prefix = f"/actions/runs/{positive_id(run_id)}"
    latest = api.get(prefix)
    bind_run(latest, context, workflow_id, event, current=not reuse)
    require(latest["id"] == run_id and latest["run_attempt"] == attempt, "latest run/attempt changed")
    run = api.get(prefix + f"/attempts/{positive_id(attempt)}")
    require(run["id"] == run_id and run["run_attempt"] == attempt, "attempt metadata mismatch")
    bind_run(run, context, workflow_id, event, current=not reuse)
    for field in ("id", "run_attempt", "workflow_id", "path", "event", "head_sha", "repository",
                  "head_repository", "pull_requests"):
        require(run[field] == latest[field] and (discovered is None or run[field] == discovered[field]),
                "discovery/run/attempt mismatch")
    jobs = api_list(api.get(prefix + f"/attempts/{attempt}/jobs?per_page=100"), "jobs", 100)
    full = [job for job in jobs if job["name"] == "full-runtime"]
    require(len(full) == 1, "missing/ambiguous full job")
    job = full[0]
    require(positive_id(job["run_id"]) == run_id and positive_id(job["run_attempt"]) == attempt
            and job["head_sha"] == run["head_sha"] and job["status"] == "completed"
            and job["conclusion"] == "success", "full job not successful for exact attempt")
    artifacts = api_list(api.get(prefix + "/artifacts?per_page=100"), "artifacts", 100)
    matches = [artifact for artifact in artifacts
               if artifact["name"] == f"pa48-full-evidence-{run_id}-{attempt}"]
    require(len(matches) == 1, "missing/ambiguous evidence artifact")
    artifact = matches[0]
    identifier = positive_id(artifact["id"])
    association = artifact["workflow_run"]
    expiry = datetime.fromisoformat(artifact["expires_at"].replace("Z", "+00:00"))
    require(artifact["expired"] is False and expiry.tzinfo is not None
            and expiry > api.now()
            and type(artifact["size_in_bytes"]) is int and 0 < artifact["size_in_bytes"] <= 65536
            and positive_id(association["id"]) == run_id
            and positive_id(association["repository_id"]) == context["repository_id"]
            and positive_id(association["head_repository_id"]) == run["head_repository"]["id"]
            and association["head_sha"] == run["head_sha"]
            and (artifact_id is None or identifier == artifact_id), "artifact provenance/expiry mismatch")
    record = verify_record(read_evidence(api.download(identifier)), context, run, reuse)
    if reuse:
        eligible_origin(record, context, git)
    api.remaining()
    return record, positive_id(job["id"]), identifier


def current_run(api, context, event):
    run = api.get(f"/actions/runs/{context['run_id']}")
    workflow_id = positive_id(run["workflow_id"])
    bind_run(run, context, workflow_id, event, current=True)
    return workflow_id


def classify(event, env, git, api_factory=ActionsAPI):
    outputs = dict.fromkeys(OUTPUTS, "")
    outputs.update(full_required="true", reason="full_required")
    try:
        context = current_context(event, env, git)
        outputs.update(tested_sha=context["tested_sha"], runtime_tree=context["runtime_tree"])
        if not eligible_event(event, env):
            return outputs
        api = api_factory(env["GITHUB_REPOSITORY"], env.get("GH_TOKEN", ""))
        git.deadline = api.deadline
        workflow_id = current_run(api, context, event)
        candidates = api_list(api.get(f"/actions/workflows/{workflow_id}/runs?event=pull_request&status=success&per_page=20"),
                              "workflow_runs", 20, window=True)
        require([run["id"] for run in candidates] == sorted((run["id"] for run in candidates), reverse=True),
                "unordered run discovery")
        for run in candidates:
            try:
                bind_run(run, context, workflow_id, event)
                record, job_id, artifact_id = verify_origin(
                    api, context, event, git, workflow_id, run["id"], run["run_attempt"], discovered=run)
                outputs.update(full_required="false", reason="reuse_verified", origin_run=str(record["run_id"]),
                               origin_attempt=str(record["run_attempt"]), origin_artifact=str(artifact_id))
                return outputs
            except LookupTimeout:
                raise
            except Exception:
                api.remaining()
        outputs["reason"] = "full_no_origin"
    except Exception:
        outputs.update(full_required="true", reason="full_unavailable", origin_run="", origin_attempt="", origin_artifact="")
    return outputs


def attest(event, env, git):
    context = current_context(event, env, git)
    require(env["GITHUB_JOB"] == "full-runtime", "wrong attestation job")
    directory = Path(env["RUNNER_TEMP"]) / "pa48-full-evidence"
    directory.mkdir(exist_ok=False)
    (directory / "evidence.json").write_text(json.dumps(context, sort_keys=True) + "\n", encoding="utf-8")
    return context


def resolve(needs, event, env, git, api_factory=ActionsAPI):
    require(type(needs) is dict and set(needs) == {"classify", "fast-java", "fast-contracts", "full-runtime"}, "invalid needs")
    for name in ("classify", "fast-java", "fast-contracts"):
        require(needs[name]["result"] == "success", "classification/fast job not successful")
    outputs = needs["classify"]["outputs"]
    origin_fields = {"origin_run", "origin_attempt", "origin_artifact"}
    require(type(outputs) is dict and OUTPUTS - origin_fields <= set(outputs) <= OUTPUTS,
            "missing/unexpected classification outputs")
    require(all(type(value) is str for value in outputs.values()), "invalid classification output types")
    outputs = dict.fromkeys(origin_fields, "") | outputs
    context = current_context(event, env, git)
    require(outputs["tested_sha"] == context["tested_sha"] and outputs["runtime_tree"] == context["runtime_tree"],
            "classification identity mismatch")
    required = outputs["full_required"]
    require(required in {"true", "false"}, "invalid full_required")
    reuse = required == "false"
    if reuse:
        require(eligible_event(event, env) and outputs["reason"] == "reuse_verified"
                and needs["full-runtime"]["result"] == "skipped", "invalid reuse state")
        run_id, attempt, artifact_id = (env_id(outputs[field]) for field in
                                         ("origin_run", "origin_attempt", "origin_artifact"))
    else:
        require(needs["full-runtime"]["result"] == "success"
                and outputs["reason"] in {"full_required", "full_no_origin", "full_unavailable"}
                and all(outputs[field] == "" for field in ("origin_run", "origin_attempt", "origin_artifact")),
                "invalid executed state")
        run_id, attempt, artifact_id = context["run_id"], context["run_attempt"], None
    api = api_factory(env["GITHUB_REPOSITORY"], env.get("GH_TOKEN", ""))
    git.deadline = api.deadline
    workflow_id = current_run(api, context, event)
    record, job_id, artifact_id = verify_origin(api, context, event, git, workflow_id,
                                               run_id, attempt, artifact_id, reuse)
    return (f"FULL {'REUSED' if reuse else 'EXECUTED'} — run={run_id} attempt={attempt} job={job_id} "
            f"artifact={artifact_id} original_tested={record['tested_sha']} current_tested={context['tested_sha']} "
            f"head={context['head_sha']} base={context['base_sha']} tree={context['runtime_tree']}")


@contextmanager
def lookup_deadline():
    def expired(signum, frame):
        raise LookupTimeout("45-second lookup deadline")
    previous = signal.signal(signal.SIGALRM, expired)
    signal.setitimer(signal.ITIMER_REAL, 45)
    try:
        yield
    finally:
        signal.setitimer(signal.ITIMER_REAL, 0)
        signal.signal(signal.SIGALRM, previous)


def policy_command(command):
    env = os.environ
    with lookup_deadline():
        event = strict_json(Path(env["GITHUB_EVENT_PATH"]).read_bytes())
        git = Git(deadline=time.monotonic() + 45)
        if command == "classify":
            outputs = classify(event, env, git, ActionsAPI)
            with open(env["GITHUB_OUTPUT"], "a", encoding="utf-8") as stream:
                for key in sorted(outputs):
                    require(re.fullmatch(r"[A-Za-z0-9_]*", outputs[key]), "unsafe output")
                    stream.write(f"{key}={outputs[key]}\n")
            summary = (f"event={env['GITHUB_EVENT_NAME']} full_required={outputs['full_required']} "
                       f"reason={outputs['reason']} tested={outputs['tested_sha']} tree={outputs['runtime_tree']}")
            if outputs["tested_sha"] and env["GITHUB_EVENT_NAME"] == "pull_request":
                summary += (f" action={event['action']} pr={event['pull_request']['number']} "
                            f"head={event['pull_request']['head']['sha']} base={event['pull_request']['base']['sha']}")
        elif command == "attest":
            record = attest(event, env, git)
            summary = f"Full attestation created: tested={record['tested_sha']} tree={record['runtime_tree']}"
        else:
            summary = resolve(strict_json(env["NEEDS_JSON"].encode()), event, env, git, ActionsAPI)
    print(summary)
    if env.get("GITHUB_STEP_SUMMARY"):
        with open(env["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as stream:
            stream.write(summary + "\n")


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("command", choices=["unit-reports", "classify", "attest", "resolve"])
    arguments = parser.parse_args(argv)
    try:
        if arguments.command != "unit-reports":
            policy_command(arguments.command)
            return 0
        started_ns = int(os.environ.get("CI_UNIT_STARTED_NS", "0"))
        classes, methods = validate_unit_reports(
            Path("backend/src/test/java"), Path("backend/target/surefire-reports"), started_ns
        )
    except Exception as error:
        print(f"{arguments.command}: verification failed ({type(error).__name__}); full recovery required", file=sys.stderr)
        if arguments.command == "unit-reports":
            print(str(error), file=sys.stderr)
        return 1
    print(f"unit-reports: {classes} classes / {methods} methods; failures=0 errors=0 skipped=0")
    return 0


if __name__ == "__main__":
    sys.exit(main())
