"""Offline report rejection fixtures and S1 independence/lock contracts."""

from contextlib import redirect_stderr, redirect_stdout
import copy
from datetime import datetime, timezone
import hashlib
import io
import json
import os
from pathlib import Path
import re
import socket
import stat
import subprocess
import tempfile
import time
import unittest
import urllib.error
import warnings
import zipfile
from unittest.mock import patch
import xml.etree.ElementTree as ET

import ci_validation as validation


class OfflineTests(unittest.TestCase):
    def setUp(self):
        for target in ("socket.create_connection", "socket.socket.connect", "socket.getaddrinfo"):
            blocker = patch(target, side_effect=AssertionError("network disabled in helper tests"))
            blocker.start()
            self.addCleanup(blocker.stop)


class UnitReportTests(OfflineTests):
    def setUp(self):
        super().setUp()
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name)
        self.source = self.root / "src"
        self.reports = self.root / "reports"
        (self.source / "example").mkdir(parents=True)
        self.reports.mkdir()
        self.java = self.source / "example/AlphaTests.java"
        self.java.write_text(
            "package example;\nclass AlphaTests {\n"
            "@Test\nvoid first() {}\n@Test public void second() {}\n}\n", encoding="utf-8"
        )
        self.started_ns = time.time_ns() - 1_000_000_000
        self.report = self.reports / "TEST-example.AlphaTests.xml"
        self.write_report()

    def write_report(self):
        suite = ET.Element("testsuite", name="example.AlphaTests", tests="2",
                           failures="0", errors="0", skipped="0")
        for name in ("first", "second"):
            ET.SubElement(suite, "testcase", classname="example.AlphaTests", name=name)
        ET.ElementTree(suite).write(self.report, encoding="utf-8")

    def change_report(self, mutate):
        suite = ET.parse(self.report).getroot()
        mutate(suite)
        ET.ElementTree(suite).write(self.report, encoding="utf-8")

    def validate(self):
        return validation.validate_unit_reports(self.source, self.reports, self.started_ns, 1, 2)

    def reject(self, message):
        with self.assertRaisesRegex(validation.ValidationError, message):
            self.validate()

    def test_pa58_current_inventory_and_file_count(self):
        self.assertEqual(validation.INVENTORY, {"unit_classes": 192, "unit_methods": 1652,
                                              "integration_classes": 77, "integration_methods": 1064})
        self.assertEqual(len(validation.source_inventory(self.source, 1, 2, expected_files=1)), 1)
        with self.assertRaisesRegex(validation.ValidationError, "source file inventory"):
            validation.source_inventory(self.source, 1, 2, expected_files=2)
        (self.source / "Fixture.java").write_text("class Fixture {}", encoding="utf-8")
        with self.assertRaisesRegex(validation.ValidationError, "source file inventory"):
            validation.source_inventory(self.source, 1, 2, expected_files=1)

    def test_exact_green_inventory(self):
        self.assertEqual(self.validate(), (1, 2))

    def test_network_is_blocked(self):
        with self.assertRaisesRegex(AssertionError, "network disabled"):
            socket.create_connection(("example.invalid", 443))

    def test_it_sources_are_excluded(self):
        (self.source / "example/DatabaseIT.java").write_text("@Disabled @Test void database() {}")
        self.assertEqual(self.validate(), (1, 2))

    def test_helper_without_test_methods_is_ignored(self):
        (self.source / "example/Helper.java").write_text("@TestConfiguration class Helper {}")
        self.assertEqual(self.validate(), (1, 2))

    def test_missing_source_inventory(self):
        self.java.unlink()
        self.reject("source inventory")

    def test_extra_source_method(self):
        self.java.write_text(self.java.read_text() + "\n@Test void extra() {}")
        self.reject("source inventory")

    def test_wrong_frozen_counts(self):
        with self.assertRaisesRegex(validation.ValidationError, "expected 192/1652"):
            validation.source_inventory(self.source)

    def test_duplicate_source_method(self):
        self.java.write_text(self.java.read_text().replace("second()", "first()"))
        self.reject("duplicate source")

    def test_source_package_path_mismatch(self):
        self.java.write_text(self.java.read_text().replace("package example", "package wrong"))
        self.reject("source path/class mismatch")

    def test_source_class_rename(self):
        self.java.write_text(self.java.read_text().replace("class AlphaTests", "class RenamedTests"))
        self.reject("matching class")

    def test_missing_source_package(self):
        self.java.write_text(self.java.read_text().replace("package example;", ""))
        self.reject("missing package")

    def test_unsupported_method_convention(self):
        for annotation in ("@Test private", "@org.junit.jupiter.api.Test", "@Test static"):
            with self.subTest(annotation=annotation):
                self.java.write_text(
                    f"package example; class AlphaTests {{ {annotation} void first() {{}} }}"
                )
                self.reject("unsupported @Test")

    def test_conditional_and_dynamic_annotations(self):
        original = self.java.read_text()
        for annotation in ("Disabled", "DisabledIf", "EnabledOnOs", "EnabledIfSystemProperty",
                           "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate",
                           "Nested", "org.junit.jupiter.api.Disabled"):
            with self.subTest(annotation=annotation):
                self.java.write_text("@" + annotation + "\n" + original)
                self.reject("unsupported/conditional")

    def test_missing_report(self):
        self.report.unlink()
        self.reject("report filename")

    def test_extra_report(self):
        (self.reports / "TEST-example.ExtraTests.xml").write_bytes(self.report.read_bytes())
        self.reject("report filename")

    def test_duplicate_report_under_another_filename(self):
        (self.reports / "duplicate.xml").write_bytes(self.report.read_bytes())
        self.reject("report filename")

    def test_renamed_report(self):
        self.report.rename(self.reports / "TEST-example.RenamedTests.xml")
        self.reject("report filename")

    def test_nested_extra_report(self):
        nested = self.reports / "stale"
        nested.mkdir()
        (nested / self.report.name).write_bytes(self.report.read_bytes())
        self.reject("report filename")

    def test_symlink_report_directory(self):
        alternate = self.root / "alternate-reports"
        self.reports.rename(alternate)
        self.reports.symlink_to(alternate, target_is_directory=True)
        self.reject("report filename")

    def test_wrong_report_class(self):
        self.change_report(lambda suite: suite.set("name", "example.OtherTests"))
        self.reject("class/root mismatch")

    def test_wrong_root(self):
        self.change_report(lambda suite: setattr(suite, "tag", "testsuites"))
        self.reject("class/root mismatch")

    def test_nested_suite(self):
        self.change_report(lambda suite: ET.SubElement(suite, "testsuite"))
        self.reject("nested test report")

    def test_nested_testcase(self):
        def add_nested_case(suite):
            wrapper = ET.SubElement(suite, "wrapper")
            ET.SubElement(wrapper, "testcase", classname="example.AlphaTests", name="extra")
        self.change_report(add_nested_case)
        self.reject("nested testcase")

    def test_duplicate_case(self):
        self.change_report(lambda suite: suite.append(ET.Element(
            "testcase", classname="example.AlphaTests", name="first")))
        self.reject("XML/source inventory")

    def test_missing_extra_renamed_or_wrong_class_case(self):
        for field, value in (("name", "renamed"), ("classname", "example.Wrong")):
            with self.subTest(field=field):
                self.write_report()
                self.change_report(lambda suite: suite.find("testcase").set(field, value))
                self.reject("XML/source inventory")
        self.write_report()
        self.change_report(lambda suite: suite.remove(suite.find("testcase")))
        self.reject("XML/source inventory")

    def test_non_green_testcase_even_with_zero_totals(self):
        for result in ("skipped", "failure", "error"):
            with self.subTest(result=result):
                self.write_report()
                self.change_report(lambda suite: ET.SubElement(suite.find("testcase"), result))
                self.reject("non-green")

    def test_missing_invalid_or_non_green_counts(self):
        for field in ("tests", "failures", "errors", "skipped"):
            for value in (None, "NaN", "-1", "1"):
                with self.subTest(field=field, value=value):
                    self.write_report()
                    if value is None:
                        self.change_report(lambda suite: suite.attrib.pop(field))
                    else:
                        self.change_report(lambda suite: suite.set(field, value))
                    self.reject("non-green/incorrect")

    def test_malformed_xml(self):
        self.report.write_text("<testsuite>")
        self.reject("malformed")

    def test_stale_report(self):
        stale_ns = self.started_ns - 1
        os.utime(self.report, ns=(stale_ns, stale_ns))
        self.reject("stale/ambiguous")

    def test_future_report(self):
        future_ns = time.time_ns() + 10_000_000_000
        os.utime(self.report, ns=(future_ns, future_ns))
        self.reject("stale/ambiguous")

    def test_symlink_report(self):
        alternate = self.root / "alternate.xml"
        self.report.rename(alternate)
        self.report.symlink_to(alternate)
        self.reject("stale/ambiguous")

    def test_missing_invalid_or_future_start(self):
        for started_ns in (0, -1, None, "1", time.time_ns() + 10_000_000_000):
            with self.subTest(started_ns=started_ns):
                self.started_ns = started_ns
                self.reject("CI_UNIT_STARTED_NS")

    def test_cli_rejects_absent_or_malformed_start(self):
        for value in ("", "invalid", "0"):
            with self.subTest(value=value), patch.dict(os.environ, {"CI_UNIT_STARTED_NS": value}):
                with redirect_stderr(io.StringIO()):
                    self.assertEqual(validation.main(["unit-reports"]), 1)

    def test_cli_reports_validation_failure(self):
        with patch.object(validation, "validate_unit_reports", side_effect=validation.ValidationError("fixture")):
            with redirect_stderr(io.StringIO()) as output:
                self.assertEqual(validation.main(["unit-reports"]), 1)
            self.assertIn("fixture", output.getvalue())

    def test_cli_success(self):
        with patch.object(validation, "validate_unit_reports", return_value=(192, 1652)):
            with redirect_stdout(io.StringIO()) as output:
                self.assertEqual(validation.main(["unit-reports"]), 0)
            self.assertIn("192 classes / 1652 methods", output.getvalue())


class WorkflowContractTests(OfflineTests):
    def setUp(self):
        super().setUp()
        self.workflow = (Path(__file__).resolve().parents[1] / "workflows/ci.yml").read_text()
        self.header, jobs = self.workflow.split("\njobs:\n", 1)
        pieces = re.split(r"^  ([a-z][a-z-]*):\n", jobs, flags=re.MULTILINE)
        self.jobs = dict(zip(pieces[1::2], pieces[2::2]))

    def test_exact_s2_jobs(self):
        self.assertEqual(set(self.jobs), {"classify", "fast-java", "fast-contracts", "full-runtime", "full-evidence"})

    def test_fast_failure_does_not_suppress_full_or_hide_fast_failure(self):
        for name in ("classify", "fast-java", "fast-contracts"):
            job = self.jobs[name]
            self.assertNotRegex(job, r"(?m)^    (?:needs|if|continue-on-error):")
        self.assertIn("    needs: [classify]\n", self.jobs["full-runtime"])
        self.assertIn("    if: ${{ !cancelled() && (needs.classify.result != 'success' || "
                      "needs.classify.outputs.full_required != 'false') }}\n", self.jobs["full-runtime"])
        self.assertIn("    needs: [classify, fast-java, fast-contracts, full-runtime]\n", self.jobs["full-evidence"])
        self.assertIn("    if: ${{ always() }}\n", self.jobs["full-evidence"])
        self.assertNotIn("\nconcurrency:", self.header)

    def test_burst_candidates_share_only_full_pr_ref_lock(self):
        expected = (
            "    concurrency:\n"
            "      group: ci-full-${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}\n"
            "      cancel-in-progress: true\n"
        )
        self.assertIn(expected, self.jobs["full-runtime"])
        for name in ("classify", "fast-java", "fast-contracts", "full-evidence"):
            self.assertNotIn("    concurrency:", self.jobs[name])
        self.assertEqual(self.workflow.count("    concurrency:"), 1)
        self.assertNotIn("github.sha", expected)

    def test_fast_java_order_and_freshness(self):
        job = self.jobs["fast-java"]
        commands = ["python3 -B -m unittest discover", "test ! -e target", "CI_UNIT_STARTED_NS=",
                    "./mvnw -B -ntp test", "python3 -B .github/scripts/ci_validation.py unit-reports"]
        positions = [job.index(command) for command in commands]
        self.assertEqual(positions, sorted(positions))
        self.assertNotRegex(job, r"container-smoke|docker|failsafe|\bpackage\b|\.jar|skipTests")

    def test_all_checkouts_use_event_sha_without_credentials(self):
        for job in self.jobs.values():
            self.assertIn(
                "      - uses: actions/checkout@v4\n"
                "        with:\n"
                "          ref: ${{ github.sha }}\n"
                "          persist-credentials: false\n", job
            )

    def test_exact_events_permissions_timeouts(self):
        self.assertEqual(self.header, "name: ci\n\non:\n  workflow_dispatch:\n  push:\n"
                         "    branches: [main]\n  pull_request:\n"
                         "    types: [opened, reopened, synchronize, ready_for_review, converted_to_draft]\n\n"
                         "permissions:\n  contents: read\n")
        for name, timeout in (("classify", 5), ("fast-java", 25), ("fast-contracts", 25),
                              ("full-runtime", 180), ("full-evidence", 5)):
            self.assertIn(f"    timeout-minutes: {timeout}\n", self.jobs[name])
            self.assertIn("    runs-on: ubuntu-latest\n", self.jobs[name])
            permissions = "    permissions:\n      contents: read\n      actions: read\n"
            if name in {"classify", "full-evidence"}:
                self.assertIn(permissions, self.jobs[name])
            else:
                self.assertNotIn("    permissions:", self.jobs[name])
        self.assertEqual(self.workflow.count("GH_TOKEN:"), 2)
        self.assertNotRegex(self.workflow, r"continue-on-error|secrets\.|pull_request_target|workflow_run:")

    def test_outputs_and_full_evidence_publication(self):
        for name in validation.OUTPUTS:
            self.assertIn(f"      {name}: ${{{{ steps.assess.outputs.{name} }}}}\n", self.jobs["classify"])
        self.assertIn("        id: assess\n", self.jobs["classify"])
        self.assertIn("          NEEDS_JSON: ${{ toJSON(needs) }}\n", self.jobs["full-evidence"])
        for name in ("classify", "full-evidence"):
            self.assertIn("          fetch-depth: 0\n", self.jobs[name])
        full = self.jobs["full-runtime"]
        self.assertLess(full.index("production jar dependency firewall"), full.index("ci_validation.py attest"))
        self.assertLess(full.index("ci_validation.py attest"), full.index("actions/upload-artifact@v4"))
        self.assertIn("          name: pa48-full-evidence-${{ github.run_id }}-${{ github.run_attempt }}\n", full)
        self.assertIn("          path: ${{ runner.temp }}/pa48-full-evidence/evidence.json\n", full)
        self.assertIn("          if-no-files-found: error\n          retention-days: 30\n", full)
        self.assertNotIn("overwrite:", full)
        self.assertEqual(self.workflow.count("actions/upload-artifact@"), 1)
        self.assertNotIn("download-artifact@", self.workflow)

    def test_complete_fast_contract_commands_directories_and_pins(self):
        expected = [('assert exact node version', '.', 'node --version | grep -Fx v22.23.4'),
         ('install locked A1 toolchain', 'api/openapi', 'npm ci'),
         ('A1 s3', 'api/openapi', 'npm run check:s3'),
         ('A2 s3',
          '.',
          'node protocol/ivr/validate.mjs --stage s3 \\\n'
          '  --model protocol/ivr/v1/ivr-protocol-v1.json \\\n'
          '  --fixtures protocol/ivr/v1/fixtures \\\n'
          '  --spec docs/16-production-ivr-protocol-spec.md \\\n'
          '  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n'
          '  --a0 docs/14-production-data-model-and-flyway-schema-spec.md\n'),
         ('A3 s3',
          '.',
          'node security/validate.mjs --stage s3 \\\n'
          '  --model security/v1/security-design-v1.json \\\n'
          '  --fixtures security/v1/fixtures \\\n'
          '  --spec docs/17-production-security-design-spec.md \\\n'
          '  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n'
          '  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n'
          '  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n'
          '  --a2-fixtures protocol/ivr/v1/fixtures\n'),
         ('A4 s2',
          '.',
          'node deployment/capacity/validate.mjs --stage s2 \\\n'
          '  --template deployment/capacity/inputs.template.json \\\n'
          '  --fixtures deployment/capacity/fixtures\n'),
         ('A5 s1',
          '.',
          'node acceptance/validate.mjs --stage s1 \\\n'
          '  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n'
          '  --doc docs/19-production-acceptance-matrix.md \\\n'
          '  --fixtures acceptance/fixtures \\\n'
          '  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n'
          '  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n'
          '  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n'
          '  --a2-fixtures protocol/ivr/v1/fixtures \\\n'
          '  --a3-model security/v1/security-design-v1.json \\\n'
          '  --a3-fixtures security/v1/fixtures \\\n'
          '  --a4-calc deployment/capacity/calc.mjs \\\n'
          '  --a4-fixtures deployment/capacity/fixtures\n'),
         ('A5 s2',
          '.',
          'node acceptance/validate.mjs --stage s2 \\\n'
          '  --matrix acceptance/v1/acceptance-matrix-v1.json \\\n'
          '  --doc docs/19-production-acceptance-matrix.md \\\n'
          '  --fixtures acceptance/fixtures \\\n'
          '  --a0 docs/14-production-data-model-and-flyway-schema-spec.md \\\n'
          '  --a1-bundle tmp/openapi-client/onecall-v1.bundle.json \\\n'
          '  --a2-model protocol/ivr/v1/ivr-protocol-v1.json \\\n'
          '  --a2-fixtures protocol/ivr/v1/fixtures \\\n'
          '  --a3-model security/v1/security-design-v1.json \\\n'
          '  --a3-fixtures security/v1/fixtures \\\n'
          '  --a4-calc deployment/capacity/calc.mjs \\\n'
          '  --a4-fixtures deployment/capacity/fixtures \\\n'
          '  --check-doc-links\n')]
        commands = self.decoded_runs("fast-contracts")
        self.assertEqual(commands, [step[2] for step in expected])
        blocks = re.split(r"^      - ", self.jobs["fast-contracts"], flags=re.MULTILINE)[1:]
        actual = []
        for block in blocks:
            if not block.startswith("name:"):
                continue
            name = block.split("\n", 1)[0].removeprefix("name: ")
            directory = re.search(r"^        working-directory: (.+)$", block, re.MULTILINE)
            actual.append((name, directory[1] if directory else "."))
        self.assertEqual(actual, [(step[0], step[1]) for step in expected])
        self.assertEqual(hashlib.sha256(self.jobs["fast-contracts"].encode()).hexdigest(),
                         "d577aac6384bd66ed71bf36b8a36a0ec2e6d2cd0947610ab29cccda610105d75")

    def decoded_runs(self, name):
        lines = self.jobs[name].splitlines(keepends=True)
        commands = []
        for index, line in enumerate(lines):
            match = re.fullmatch(r"        run: (.*)\n", line)
            if not match:
                continue
            if match[1] == "|":
                body = []
                for following in lines[index + 1:]:
                    if following.strip() and not following.startswith("          "):
                        break
                    body.append(following[10:] if following.strip() else "\n")
                commands.append("".join(body).rstrip("\n") + "\n")
            else:
                commands.append(match[1])
        return commands

    def test_six_full_decoded_body_sha256(self):
        self.assertEqual([hashlib.sha256(body.encode()).hexdigest()
                          for body in self.decoded_runs("full-runtime")[:6]], [
            "8143727d8befaa8dcb401919b35d07ea41eeeab1f20b2b07b734e8b4b05f2444",
            "4c32d9892772d9b9ea466ddf678b974fceb79404511fad4fdfe177a3dec663e3",
            "73c31634e01787727e3abbb00c3d7568e4052da5c68ceb5aec3e9b4d6221d54b",
            "2e218e073cf44b63af30a28991cd57c555080602255744501b6b71b04e95d3cc",
            "e6b19c8b614582211774de2d663cfea42f4af72f9d4be426ef9e87ef799c4a88",
            "4458833a9ed51fb13c1b636ca1ce6d7def0daa510c7210f1f64ce87d3243ef9a",
        ])
        self.assertEqual(len(self.decoded_runs("full-runtime")), 7)


def evidence_zip(record, entries=None):
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w", compression=zipfile.ZIP_DEFLATED) as archive:
        if entries is None:
            archive.writestr("evidence.json", json.dumps(record))
        else:
            for name, content in entries:
                archive.writestr(name, content)
    return buffer.getvalue()


class FakeAPI:
    def __init__(self, routes, archives):
        self.routes = routes
        self.archives = archives
        self.deadline = time.monotonic() + 45
        self.calls = []
        self.now = lambda: datetime(2026, 12, 2, tzinfo=timezone.utc)

    def remaining(self):
        validation.require(time.monotonic() < self.deadline, "fixture deadline")
        return self.deadline - time.monotonic()

    def get(self, path):
        self.calls.append(path)
        self.remaining()
        response = self.routes[path]
        if isinstance(response, Exception):
            raise response
        return copy.deepcopy(response)

    def download(self, identifier):
        self.calls.append(identifier)
        self.remaining()
        return self.archives[identifier]


class PolicyTests(OfflineTests):
    @classmethod
    def setUpClass(cls):
        cls.fixture = tempfile.TemporaryDirectory(prefix="pa48-policy-")
        cls.root = Path(cls.fixture.name)
        cls.git_env = {key: value for key, value in os.environ.items() if not key.startswith("GIT_")}
        cls.git_env.update(GIT_AUTHOR_NAME="fixture", GIT_AUTHOR_EMAIL="fixture@example.invalid",
                           GIT_COMMITTER_NAME="fixture", GIT_COMMITTER_EMAIL="fixture@example.invalid",
                           GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull)
        def git(*arguments):
            return subprocess.check_output(["git", *arguments], cwd=cls.root, env=cls.git_env,
                                           stderr=subprocess.DEVNULL).decode().strip()
        cls.fixture_git = staticmethod(git)
        git("init", "-q")
        (cls.root / ".github/workflows").mkdir(parents=True)
        (cls.root / validation.WORKFLOW).write_text("policy\n")
        (cls.root / "runtime").write_text("base\n")
        git("add", ".")
        git("commit", "-qm", "base")
        cls.base = git("rev-parse", "HEAD")
        (cls.root / "runtime").write_text("product\n")
        git("add", ".")
        git("commit", "-qm", "origin head")
        cls.origin_head = git("rev-parse", "HEAD")
        (cls.root / "docs/reviews").mkdir(parents=True)
        (cls.root / "docs/reviews/evidence.md").write_text("evidence\n")
        git("add", ".")
        git("commit", "-qm", "docs descendant")
        cls.head = git("rev-parse", "HEAD")
        tree = git("rev-parse", "HEAD^{tree}")
        cls.merge = git("commit-tree", tree, "-p", cls.base, "-p", cls.head, "-m", "current merge")
        git("checkout", "--detach", "-q", cls.merge)

    @classmethod
    def tearDownClass(cls):
        cls.fixture.cleanup()

    def setUp(self):
        super().setUp()
        environment = patch.dict(os.environ, self.git_env, clear=True)
        environment.start()
        self.addCleanup(environment.stop)
        self.git = validation.Git(self.root)
        self.env = {"GITHUB_REPOSITORY": "owner/repo", "GITHUB_REPOSITORY_ID": "7",
                    "GITHUB_RUN_ID": "200", "GITHUB_RUN_ATTEMPT": "2", "GITHUB_SHA": self.merge,
                    "GITHUB_EVENT_NAME": "pull_request", "GITHUB_JOB": "full-runtime", "GH_TOKEN": "fixture"}
        self.event = {"repository": {"id": 7, "full_name": "owner/repo"}, "number": 4,
                      "action": "synchronize", "pull_request": {"number": 4,
                          "head": {"sha": self.head, "repo": {"id": 7}},
                          "base": {"sha": self.base, "repo": {"id": 7}}}}
        self.context = validation.current_context(self.event, self.env, self.git)
        self.origin = dict(self.context, run_id=100, run_attempt=3, head_sha=self.origin_head,
                           tested_sha="f" * 40, action="opened")
        self.current_run = self.run_record(self.context, current=True)
        self.origin_run = self.run_record(self.origin)
        self.routes = {
            "/actions/runs/200": self.current_run,
            "/actions/workflows/9/runs?event=pull_request&status=success&per_page=20": {
                "total_count": 1, "workflow_runs": [self.origin_run]},
        }
        self.archives = {}
        self.install_origin(self.origin, self.origin_run, 300)
        self.install_origin(self.context, self.current_run, 400)
        self.api = FakeAPI(self.routes, self.archives)
        self.factory = lambda *args: self.api

    def run_record(self, record, current=False):
        return {"id": record["run_id"], "run_attempt": record["run_attempt"], "workflow_id": 9,
                "repository": {"id": 7}, "head_repository": {"id": 7}, "path": validation.WORKFLOW,
                "event": record["event"], "head_sha": record["head_sha"] or record["tested_sha"],
                "status": "in_progress" if current else "completed", "conclusion": None if current else "success",
                "pull_requests": [{"number": 4, "head": {"sha": record["head_sha"], "repo": {"id": 7}},
                                   "base": {"sha": record["base_sha"], "repo": {"id": 7}}}]
                if record["event"] == "pull_request" else []}

    def install_origin(self, record, run, identifier):
        run_id, attempt = record["run_id"], record["run_attempt"]
        prefix = f"/actions/runs/{run_id}"
        self.routes[prefix] = run
        self.routes[prefix + f"/attempts/{attempt}"] = run
        self.routes[prefix + f"/attempts/{attempt}/jobs?per_page=100"] = {"total_count": 1, "jobs": [
            {"id": identifier + 1, "run_id": run_id, "run_attempt": attempt, "name": "full-runtime",
             "head_sha": run["head_sha"], "status": "completed", "conclusion": "success"}]}
        self.routes[prefix + "/artifacts?per_page=100"] = {"total_count": 1, "artifacts": [
            {"id": identifier, "name": f"pa48-full-evidence-{run_id}-{attempt}", "expired": False,
             "expires_at": "2027-01-01T00:00:00Z", "size_in_bytes": 1000,
             "workflow_run": {"id": run_id, "repository_id": 7, "head_repository_id": 7,
                              "head_sha": run["head_sha"]}}]}
        self.archives[identifier] = evidence_zip(record)

    def classify(self):
        return validation.classify(self.event, self.env, self.git, self.factory)

    def needs(self, outputs=None, result="skipped"):
        return {"classify": {"result": "success", "outputs": outputs or self.classify()},
                "fast-java": {"result": "success"}, "fast-contracts": {"result": "success"},
                "full-runtime": {"result": result}}

    def resolve(self, needs):
        return validation.resolve(needs, self.event, self.env, self.git, self.factory)

    def reject_classification(self):
        outputs = self.classify()
        self.assertEqual(outputs["full_required"], "true")
        self.assertTrue(all(outputs[field] == "" for field in ("origin_run", "origin_attempt", "origin_artifact")))

    def test_positive_reuse_without_before_or_historical_merge(self):
        self.assertNotIn("before", self.event)
        with self.assertRaises(validation.ValidationError):
            self.git.run("cat-file", "-e", self.origin["tested_sha"])
        self.assertEqual(self.classify()["full_required"], "false")
        self.assertIn("FULL REUSED", self.resolve(self.needs()))
        self.assertFalse(any("fetch" in str(call) for call in self.api.calls))

    def test_fake_before_has_no_effect(self):
        self.event["before"] = "bogus"
        self.assertEqual(self.classify()["full_required"], "false")

    def test_non_sync_actions_always_full_without_api(self):
        for action in ("opened", "reopened", "ready_for_review", "converted_to_draft", "edited", "", None):
            with self.subTest(action=action):
                self.event["action"] = action
                self.reject_classification()
                self.assertEqual(self.api.calls, [])

    def test_main_and_manual_always_full(self):
        for name in ("push", "workflow_dispatch"):
            with self.subTest(event=name):
                self.env["GITHUB_EVENT_NAME"] = name
                self.reject_classification()
                self.assertEqual(self.api.calls, [])

    def test_fork_and_missing_metadata_always_full(self):
        self.event["pull_request"]["head"]["repo"]["id"] = 8
        self.reject_classification()
        self.assertEqual(self.api.calls, [])
        for field in ("head", "base", "number"):
            with self.subTest(field=field):
                event = copy.deepcopy(self.event)
                del self.event["pull_request"][field]
                self.reject_classification()
                self.event = event

    def test_current_merge_head_base_repository_and_checkout_mismatch(self):
        for path, value in ((["pull_request", "head", "sha"], self.base),
                            (["pull_request", "base", "sha"], self.head),
                            (["pull_request", "base", "repo", "id"], 8),
                            (["repository", "id"], True), (["number"], True)):
            with self.subTest(path=path):
                original = copy.deepcopy(self.event)
                parent = self.event
                for key in path[:-1]:
                    parent = parent[key]
                parent[path[-1]] = value
                self.reject_classification()
                self.event = original
        self.env["GITHUB_SHA"] = self.head
        self.reject_classification()

    def test_api_current_run_binding_negatives(self):
        for field, value in (("workflow_id", True), ("path", "other.yml"), ("id", 199),
                             ("run_attempt", 1), ("head_sha", self.base), ("event", "push")):
            with self.subTest(field=field):
                original = self.current_run[field]
                self.current_run[field] = value
                self.reject_classification()
                self.current_run[field] = original

    def test_origin_run_provenance_negatives(self):
        changes = [("id", 200), ("run_attempt", 2), ("workflow_id", 10), ("path", "other.yml"),
                   ("event", "push"), ("status", "in_progress"), ("conclusion", "cancelled"),
                   ("head_sha", self.merge), ("repository", {"id": 8}),
                   ("head_repository", {"id": 8}), ("pull_requests", []),
                   ("pull_requests", self.origin_run["pull_requests"] * 2)]
        for field, value in changes:
            with self.subTest(field=field, value=value):
                original = self.origin_run[field]
                self.origin_run[field] = value
                self.reject_classification()
                self.origin_run[field] = original

    def test_pr_association_negatives(self):
        request = self.origin_run["pull_requests"][0]
        for side, field, value in (("head", "sha", self.merge), ("base", "sha", self.head),
                                    ("head", "repo", {"id": 8}), ("base", "repo", {"id": 8})):
            with self.subTest(side=side, field=field):
                original = request[side][field]
                request[side][field] = value
                self.reject_classification()
                request[side][field] = original
        request["number"] = 5
        self.reject_classification()

    def test_job_negatives(self):
        payload = self.routes["/actions/runs/100/attempts/3/jobs?per_page=100"]
        job = payload["jobs"][0]
        for field, value in (("id", True), ("run_id", 99), ("run_attempt", 2),
                             ("name", "full-evidence"), ("head_sha", self.merge), ("status", "queued"),
                             ("conclusion", "skipped"), ("conclusion", "failure"), ("conclusion", "cancelled")):
            with self.subTest(field=field, value=value):
                original = job[field]
                job[field] = value
                self.reject_classification()
                job[field] = original
        duplicate = dict(job, id=999)
        payload.update(total_count=2, jobs=[job, duplicate])
        self.reject_classification()

    def test_artifact_provenance_negatives(self):
        payload = self.routes["/actions/runs/100/artifacts?per_page=100"]
        artifact = payload["artifacts"][0]
        for field, value in (("id", True), ("name", "pa48-full-evidence-100-2"), ("expired", True),
                             ("expired", 0), ("expires_at", "2025-01-01T00:00:00Z"),
                             ("expires_at", "bad"), ("size_in_bytes", 65537), ("size_in_bytes", True)):
            with self.subTest(field=field, value=value):
                original = artifact[field]
                artifact[field] = value
                self.reject_classification()
                artifact[field] = original
        for field, value in (("id", 99), ("repository_id", 8), ("head_repository_id", 8), ("head_sha", self.merge)):
            with self.subTest(association=field):
                original = artifact["workflow_run"][field]
                artifact["workflow_run"][field] = value
                self.reject_classification()
                artifact["workflow_run"][field] = original
        payload.update(total_count=2, artifacts=[artifact, dict(artifact, id=999)])
        self.reject_classification()

    def test_api_truncation_errors_deadline_and_empty_discovery(self):
        for route, payload in list(self.routes.items()):
            if "total_count" not in payload or "/200" in route:
                continue
            with self.subTest(route=route):
                count = payload["total_count"]
                payload["total_count"] = 101
                self.reject_classification()
                payload["total_count"] = count
        for code in (403, 404, 429, 500):
            with self.subTest(code=code):
                self.routes["/actions/runs/200"] = urllib.error.HTTPError("fixture", code, "", {}, None)
                self.reject_classification()
        self.routes["/actions/runs/200"] = self.current_run
        self.api.deadline = time.monotonic() - 1
        self.reject_classification()
        self.api.deadline = time.monotonic() + 45
        self.git.deadline = None
        self.routes["/actions/workflows/9/runs?event=pull_request&status=success&per_page=20"] = {
            "total_count": 0, "workflow_runs": []}
        self.reject_classification()

    def test_record_all_fields_strict_types_and_values(self):
        for field in self.origin:
            for value in (None, True, "wrong", [], {}):
                if value == self.origin[field] and type(value) is type(self.origin[field]):
                    continue
                with self.subTest(field=field, value=value):
                    record = dict(self.origin)
                    record[field] = value
                    self.archives[300] = evidence_zip(record)
                    self.reject_classification()
        self.archives[300] = evidence_zip(dict(self.origin, extra=1))
        self.reject_classification()
        record = dict(self.origin)
        del record["schema"]
        self.archives[300] = evidence_zip(record)
        self.reject_classification()

    def test_origin_ancestry_empty_diff_base_digest_and_workflow_negatives(self):
        for field, value in (("head_sha", self.head), ("head_sha", "e" * 40),
                             ("base_sha", self.head), ("runtime_tree", "a" * 64),
                             ("workflow_blob", "a" * 40), ("action", "edited")):
            with self.subTest(field=field):
                record = dict(self.origin, **{field: value})
                run = self.run_record(record)
                self.install_origin(record, run, 300)
                self.routes["/actions/workflows/9/runs?event=pull_request&status=success&per_page=20"]["workflow_runs"] = [run]
                self.reject_classification()

    def test_proof_loss_after_classification_fails_resolution(self):
        needs = self.needs()
        for failure in ("deleted", "expired", "archive", "job", "artifact_id", "base", "digest", "diff"):
            with self.subTest(failure=failure):
                routes, archives = copy.deepcopy(self.routes), copy.deepcopy(self.archives)
                if failure == "deleted":
                    del self.routes["/actions/runs/100/artifacts?per_page=100"]
                elif failure == "expired":
                    self.routes["/actions/runs/100/artifacts?per_page=100"]["artifacts"][0]["expired"] = True
                elif failure == "archive":
                    self.archives[300] = b"broken"
                elif failure == "job":
                    self.routes["/actions/runs/100/attempts/3/jobs?per_page=100"]["jobs"][0]["conclusion"] = "cancelled"
                elif failure == "artifact_id":
                    self.routes["/actions/runs/100/artifacts?per_page=100"]["artifacts"][0]["id"] = 999
                elif failure in {"base", "digest"}:
                    self.archives[300] = evidence_zip(dict(self.origin, **{
                        "base_sha" if failure == "base" else "runtime_tree": "a" * (40 if failure == "base" else 64)}))
                else:
                    original_run = self.git.run
                    def lost_diff(*arguments):
                        if arguments[0] == "diff":
                            raise validation.ValidationError("lost docs comparison")
                        return original_run(*arguments)
                    with patch.object(self.git, "run", side_effect=lost_diff):
                        with self.assertRaises(Exception):
                            self.resolve(needs)
                if failure != "diff":
                    with self.assertRaises(Exception):
                        self.resolve(needs)
                self.routes.clear()
                self.routes.update(routes)
                self.archives.clear()
                self.archives.update(archives)

    def test_needs_exhaustive_result_combinations(self):
        needs = self.needs()
        for name in needs:
            for result in ("success", "failure", "cancelled", "skipped", "", None):
                if result == needs[name]["result"]:
                    continue
                with self.subTest(job=name, result=result):
                    changed = copy.deepcopy(needs)
                    changed[name]["result"] = result
                    with self.assertRaises(Exception):
                        self.resolve(changed)

    def test_missing_and_malformed_needs_and_outputs(self):
        needs = self.needs()
        for field in needs:
            changed = copy.deepcopy(needs)
            del changed[field]
            with self.assertRaises(Exception):
                self.resolve(changed)
        for field in validation.OUTPUTS:
            for value in (None, True, "", "bad\nvalue"):
                changed = copy.deepcopy(needs)
                changed["classify"]["outputs"][field] = value
                with self.subTest(field=field, value=value), self.assertRaises(Exception):
                    self.resolve(changed)

    def test_full_executed_current_attempt_while_run_in_progress(self):
        self.event["action"] = "opened"
        self.context = validation.current_context(self.event, self.env, self.git)
        self.archives[400] = evidence_zip(self.context)
        self.assertEqual(self.current_run["status"], "in_progress")
        self.assertIn("FULL EXECUTED", self.resolve(self.needs(result="success")))

    def test_hosted_needs_omits_empty_classification_outputs(self):
        needs = json.loads('''{
          "classify": {
            "outputs": {
              "full_required": "true",
              "runtime_tree": "fixture-tree",
              "tested_sha": "fixture-sha",
              "reason": "full_no_origin"
            },
            "result": "success"
          },
          "fast-java": {"outputs": {}, "result": "success"},
          "fast-contracts": {"outputs": {}, "result": "success"},
          "full-runtime": {"outputs": {}, "result": "success"}
        }''')
        needs["classify"]["outputs"].update(
            runtime_tree=self.context["runtime_tree"], tested_sha=self.context["tested_sha"])
        original = copy.deepcopy(needs)
        self.assertEqual(set(needs["classify"]["outputs"]),
                         {"full_required", "runtime_tree", "tested_sha", "reason"})
        self.assertIn("FULL EXECUTED", self.resolve(needs))
        self.assertEqual(needs, original)
        self.assertIn(400, self.api.calls)

    def test_executed_full_normalizes_only_missing_origin_outputs(self):
        fields = ("origin_run", "origin_attempt", "origin_artifact")
        for reason in ("full_required", "full_no_origin", "full_unavailable"):
            for missing_mask in range(8):
                outputs = dict.fromkeys(validation.OUTPUTS, "")
                outputs.update(full_required="true", reason=reason,
                               runtime_tree=self.context["runtime_tree"], tested_sha=self.context["tested_sha"])
                for index, field in enumerate(fields):
                    if missing_mask & (1 << index):
                        del outputs[field]
                with self.subTest(reason=reason, missing_mask=missing_mask):
                    self.assertIn("FULL EXECUTED", self.resolve(self.needs(outputs, result="success")))

    def test_missing_required_and_unknown_classification_outputs_fail(self):
        for reuse in (False, True):
            needs = self.needs()
            if not reuse:
                needs["classify"]["outputs"].update(full_required="true", reason="full_no_origin",
                                                  origin_run="", origin_attempt="", origin_artifact="")
                needs["full-runtime"]["result"] = "success"
            for field in ("full_required", "runtime_tree", "tested_sha", "reason"):
                changed = copy.deepcopy(needs)
                del changed["classify"]["outputs"][field]
                with self.subTest(reuse=reuse, missing=field), self.assertRaises(validation.ValidationError):
                    self.resolve(changed)
            for field in ("origin_runs", "origin_atempt", "origin_artifacts", "unexpected"):
                changed = copy.deepcopy(needs)
                changed["classify"]["outputs"][field] = ""
                with self.subTest(reuse=reuse, unknown=field), self.assertRaises(validation.ValidationError):
                    self.resolve(changed)

    def test_origin_outputs_remain_strict_for_executed_and_reused_full(self):
        for reuse in (False, True):
            needs = self.needs()
            if not reuse:
                needs["classify"]["outputs"].update(full_required="true", reason="full_no_origin",
                                                  origin_run="", origin_attempt="", origin_artifact="")
                needs["full-runtime"]["result"] = "success"
            for field in ("origin_run", "origin_attempt", "origin_artifact"):
                values = (None, True, 100, [], {}, "bad", "0", "-1", "1\n")
                values += ("",) if reuse else ("100",)
                for value in values:
                    changed = copy.deepcopy(needs)
                    changed["classify"]["outputs"][field] = value
                    with self.subTest(reuse=reuse, field=field, value=value):
                        with self.assertRaises(validation.ValidationError):
                            self.resolve(changed)
                if reuse:
                    changed = copy.deepcopy(needs)
                    del changed["classify"]["outputs"][field]
                    with self.subTest(missing=field), self.assertRaises(validation.ValidationError):
                        self.resolve(changed)

    def test_reuse_requires_verified_reason(self):
        for reason in ("", "full_required", "full_no_origin", "full_unavailable", "unknown"):
            needs = self.needs()
            needs["classify"]["outputs"]["reason"] = reason
            with self.subTest(reason=reason), self.assertRaises(validation.ValidationError):
                self.resolve(needs)

    def test_current_evidence_wrong_attempt_and_tampering_fail(self):
        self.event["action"] = "opened"
        self.archives[400] = evidence_zip(dict(self.context, action="opened", run_attempt=1))
        with self.assertRaises(Exception):
            self.resolve(self.needs(result="success"))
        self.archives[400] = evidence_zip(dict(self.context, action="opened", tested_sha=self.head))
        with self.assertRaises(Exception):
            self.resolve(self.needs(result="success"))

    def test_full_required_rejects_every_non_success_result(self):
        self.event["action"] = "opened"
        self.archives[400] = evidence_zip(dict(self.context, action="opened"))
        for result in ("failure", "cancelled", "skipped", "", None):
            with self.subTest(result=result), self.assertRaises(Exception):
                self.resolve(self.needs(result=result))

    def test_main_manual_and_fork_full_resolution(self):
        for event_name in ("push", "workflow_dispatch", "pull_request"):
            with self.subTest(event=event_name):
                self.env["GITHUB_EVENT_NAME"] = event_name
                if event_name == "pull_request":
                    self.event["pull_request"]["head"]["repo"]["id"] = 8
                context = validation.current_context(self.event, self.env, self.git)
                run = self.run_record(context, current=True)
                if event_name == "pull_request":
                    run["head_repository"]["id"] = 8
                    run["pull_requests"][0]["head"]["repo"]["id"] = 8
                self.install_origin(context, run, 400)
                if event_name == "pull_request":
                    self.routes["/actions/runs/200/artifacts?per_page=100"]["artifacts"][0]["workflow_run"]["head_repository_id"] = 8
                self.assertIn("FULL EXECUTED", self.resolve(self.needs(result="success")))

    def test_latest_attempt_or_discovered_metadata_change_is_not_reused(self):
        saved = self.needs()
        latest = copy.deepcopy(self.origin_run)
        latest["run_attempt"] = 4
        self.routes["/actions/runs/100"] = latest
        self.reject_classification()
        with self.assertRaises(Exception):
            self.resolve(saved)
        self.routes["/actions/runs/100"] = self.origin_run
        attempt = copy.deepcopy(self.origin_run)
        attempt["pull_requests"][0]["head"]["sha"] = self.base
        attempt["head_sha"] = self.base
        self.routes["/actions/runs/100/attempts/3"] = attempt
        self.reject_classification()

    def test_invalid_candidate_can_fall_through_within_window(self):
        invalid = dict(self.origin_run, id=150, conclusion="cancelled")
        discovery = self.routes["/actions/workflows/9/runs?event=pull_request&status=success&per_page=20"]
        discovery.update(total_count=2, workflow_runs=[invalid, self.origin_run])
        self.assertEqual(self.classify()["origin_run"], "100")

    def test_docs_guard_cannot_be_replaced_by_equal_digest(self):
        original_run = self.git.run
        for path in (b"backend/Runtime.java", b"docs/gateflow/pa34-plan.md", b".github/workflows/ci.yml"):
            def changed_diff(*arguments):
                if arguments[0] == "diff":
                    self.assertEqual(arguments, ("diff", "--raw", "-z", "--no-renames",
                                                  self.origin_head + ".." + self.head, "--"))
                    return PathArchiveTests().raw(path=path)
                return original_run(*arguments)
            with self.subTest(path=path), patch.object(self.git, "run", side_effect=changed_diff):
                self.reject_classification()

    def test_resolver_repeats_ancestry_diff_and_current_projection(self):
        saved = self.needs()
        with patch.object(self.git, "run", wraps=self.git.run) as calls:
            self.assertIn("FULL REUSED", self.resolve(saved))
        arguments = [call.args[0] for call in calls.call_args_list]
        for command in ("ls-tree", "cat-file", "merge-base", "diff"):
            self.assertIn(command, arguments)

    def test_shallow_full_checkout_can_validate_actual_commit_parents(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run(["git", "clone", "--quiet", "--no-local", "--depth=1", str(self.root), directory],
                           env=self.git_env, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=True)
            shallow = validation.Git(directory)
            self.assertEqual(shallow.text("rev-list", "--parents", "-n", "1", self.merge), self.merge)
            self.assertEqual(validation.current_context(self.event, self.env, shallow), self.context)
            self.reject_classification_with_git(shallow)

    def reject_classification_with_git(self, git):
        outputs = validation.classify(self.event, self.env, git, self.factory)
        self.assertEqual(outputs["full_required"], "true")

    def test_cli_classify_attest_resolve_and_safe_outputs(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            event_path, output_path, summary_path = (root / name for name in ("event.json", "output", "summary"))
            event_path.write_text(json.dumps(self.event))
            environment = dict(self.env, GITHUB_EVENT_PATH=str(event_path), GITHUB_OUTPUT=str(output_path),
                               GITHUB_STEP_SUMMARY=str(summary_path), RUNNER_TEMP=directory,
                               NEEDS_JSON=json.dumps(self.needs()))
            with patch.dict(os.environ, environment), patch.object(validation, "Git", return_value=self.git), \
                    patch.object(validation, "ActionsAPI", return_value=self.api), redirect_stdout(io.StringIO()):
                for command in ("classify", "attest", "resolve"):
                    self.assertEqual(validation.main([command]), 0)
                written = dict(line.split("=", 1) for line in output_path.read_text().splitlines())
                self.assertEqual(set(written), validation.OUTPUTS)
                self.assertEqual(written["full_required"], "false")
                self.assertIn("FULL REUSED", summary_path.read_text())
                self.assertNotIn("fixture", summary_path.read_text())
                with patch.dict(os.environ, {"NEEDS_JSON": "{}"}), redirect_stderr(io.StringIO()):
                    self.assertEqual(validation.main(["resolve"]), 1)

    def test_timeout_does_not_continue_candidates_or_emit_reuse(self):
        with patch.object(self.api, "get", side_effect=validation.LookupTimeout("fixture")) as calls:
            self.reject_classification()
        self.assertEqual(calls.call_count, 1)

    def test_cancelled_current_workflow_never_resolves_green(self):
        needs = self.needs()
        self.current_run["conclusion"] = "cancelled"
        with self.assertRaises(Exception):
            self.resolve(needs)

    def test_burst_latest_incomplete_candidates_do_not_replace_completed_origin(self):
        discovery = self.routes["/actions/workflows/9/runs?event=pull_request&status=success&per_page=20"]
        burst = [dict(self.origin_run, id=identifier, status=status, conclusion=conclusion)
                 for identifier, status, conclusion in ((199, "in_progress", None), (198, "queued", None),
                                                        (197, "completed", "cancelled"))]
        discovery.update(total_count=4, workflow_runs=burst + [self.origin_run])
        self.assertEqual(self.classify()["origin_run"], "100")
        for changed in burst:
            discovery.update(total_count=1, workflow_runs=[changed])
            self.reject_classification()

    def test_real_nonancestor_head_rejected(self):
        record = dict(self.origin, head_sha=self.merge)
        run = self.run_record(record)
        self.install_origin(record, run, 300)
        self.routes["/actions/workflows/9/runs?event=pull_request&status=success&per_page=20"]["workflow_runs"] = [run]
        self.reject_classification()

    def test_attest_wrong_job_and_invalid_merge_never_publishes(self):
        with tempfile.TemporaryDirectory() as directory:
            self.env["RUNNER_TEMP"] = directory
            self.env["GITHUB_JOB"] = "fast-java"
            with self.assertRaises(Exception):
                validation.attest(self.event, self.env, self.git)
            self.assertEqual(list(Path(directory).iterdir()), [])
            self.env["GITHUB_JOB"] = "full-runtime"
            self.event["pull_request"]["base"]["sha"] = self.head
            with self.assertRaises(Exception):
                validation.attest(self.event, self.env, self.git)
            self.assertEqual(list(Path(directory).iterdir()), [])

    def test_attest_independently_computes_exact_json_without_artifact_id(self):
        with tempfile.TemporaryDirectory() as directory:
            self.env["RUNNER_TEMP"] = directory
            record = validation.attest(self.event, self.env, self.git)
            files = list(Path(directory).rglob("*"))
            self.assertEqual([path.name for path in files if path.is_file()], ["evidence.json"])
            self.assertEqual(json.loads(files[-1].read_text()), self.context)
            self.assertEqual(record, self.context)
            self.assertNotIn("artifact_id", record)
            with self.assertRaises(Exception):
                validation.attest(self.event, self.env, self.git)
        self.env["GITHUB_SHA"] = self.head
        with self.assertRaises(Exception):
            validation.attest(self.event, self.env, self.git)


class PathArchiveTests(OfflineTests):
    def test_exact_path_positives(self):
        for path in (b"docs/gateflow/project-execution-control.md", b"docs/reviews/A_1.-.md",
                     b"docs/gateflow/pa48-ci-final-closeout.md"):
            with self.subTest(path=path):
                self.assertTrue(validation.is_evidence_doc(path))

    def test_path_negatives(self):
        for path in (b"docs/reviews/x.tmd", b"docs/gateflow/pa48-x-final-closeoutXmd", b"docs/reviews/x.md/x.md",
                     b"docs/reviews/x/y.md", b"docs/gateflow/a4-x-final-closeout.md", b"docs/gateflow/pa48-plan.md",
                     b"docs/operations/ci-validation-layering.md", b"backend/README.md", b"docs/reviews/x.MD",
                     b"/docs/reviews/x.md", b"docs/reviews/../x.md", b"docs//reviews/x.md", b"docs/./reviews/x.md",
                     b"docs\\reviews\\x.md", b"docs/reviews/\xff.md", b"docs/reviews/x\n.md", b"docs/reviews/x\x7f.md",
                     "docs/reviews/x\u0080.md".encode(), b"docs/reviews/x.md\0", b"", b"README.md"):
            with self.subTest(path=path):
                try:
                    self.assertFalse(validation.is_evidence_doc(path))
                except (validation.ValidationError, UnicodeError):
                    pass

    def raw(self, status=b"A", old_mode=b"000000", new_mode=b"100644", path=b"docs/reviews/x.md"):
        old_oid = b"0" * 40 if status == b"A" else b"1" * 40
        return b":" + old_mode + b" " + new_mode + b" " + old_oid + b" " + b"2" * 40 + b" " + status + b"\0" + path + b"\0"

    def test_raw_add_modify_positive_and_all_modes_status_negatives(self):
        self.assertEqual(validation.parse_changes(self.raw()), [b"docs/reviews/x.md"])
        validation.parse_changes(self.raw(b"M", b"100644"))
        negatives = [b"", self.raw()[:-1], self.raw() + self.raw(), self.raw(path=b"unknown"),
                     self.raw().replace(b"2" * 40, b"0" * 40), self.raw() + b"extra\0"]
        negatives += [self.raw(status=status) for status in (b"D", b"R100", b"C100", b"T", b"U", b"X")]
        negatives += [self.raw(new_mode=mode) for mode in (b"100755", b"120000", b"040000", b"160000")]
        negatives += [self.raw(b"M", mode) for mode in (b"000000", b"100755", b"120000")]
        for raw in negatives:
            with self.subTest(raw=raw), self.assertRaises(Exception):
                validation.parse_changes(raw)

    def test_runtime_identity_exact_raw_projection_modes_and_unknowns(self):
        class TreeGit:
            def __init__(self, raw):
                self.raw = raw

            def run(self, *args):
                return self.raw
        runtime = b"100644 blob " + b"1" * 40 + b"\tbackend/runtime\0"
        doc = b"100644 blob " + b"2" * 40 + b"\tdocs/reviews/x.md\0"
        identity = validation.runtime_identity("a" * 40, TreeGit(runtime + doc))
        self.assertEqual(identity, hashlib.sha256(b"pa48-runtime-v1\0" + runtime).hexdigest())
        for raw in (doc.replace(b"100644", b"100755"), doc.replace(b"100644", b"120000"),
                    doc.replace(b"docs/reviews/x.md", b"docs/gateflow/pa48-plan.md"),
                    doc.replace(b"2" * 40, b"3" * 40).replace(b"docs/reviews/x.md", b"new-file")):
            self.assertNotEqual(identity, validation.runtime_identity("a" * 40, TreeGit(runtime + raw)))
        for raw in (runtime[:-1], runtime + runtime, b"broken\0", runtime.replace(b"100644", b"040000"),
                    runtime.replace(b"blob", b"commit"), runtime.replace(b"backend/runtime", b"../runtime")):
            with self.subTest(raw=raw), self.assertRaises(Exception):
                validation.runtime_identity("a" * 40, TreeGit(raw))

    def test_archive_boundaries_and_json_negatives(self):
        self.assertEqual(validation.read_evidence(evidence_zip({"ok": 1})), {"ok": 1})
        large = evidence_zip({}, [("evidence.json", b" " * 16385)])
        entries = [("../evidence.json", b"{}"), ("/evidence.json", b"{}"), ("x/evidence.json", b"{}"),
                   ("evidence.json/", b"{}"), ("evidence.json", b"not json"),
                   ("evidence.json", b'{"x":1,"x":2}'), ("evidence.json", b'{"x":NaN}'),
                   ("evidence.json", b"\xff")]
        archives = [large, b"bad", b"x" * 65537, evidence_zip({}, [("extra", b"{}"), ("evidence.json", b"{}")])]
        archives += [evidence_zip({}, [entry]) for entry in entries]
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            archives.append(evidence_zip({}, [("evidence.json", b"{}"), ("evidence.json", b"{}")]))
        symlink = zipfile.ZipInfo("evidence.json")
        symlink.create_system = 3
        symlink.external_attr = (stat.S_IFLNK | 0o777) << 16
        archives.append(evidence_zip({}, [(symlink, b"{}")]))
        for raw in archives:
            with self.subTest(size=len(raw)), self.assertRaises(Exception):
                validation.read_evidence(raw)

    def test_archive_exact_limits_crc_encryption_nul_and_nonregular_entries(self):
        exact = b'{}' + b' ' * 16382
        self.assertEqual(validation.read_evidence(evidence_zip({}, [("evidence.json", exact)])), {})
        raw = evidence_zip({})
        self.assertEqual(validation.read_evidence(raw + b' ' * (65536 - len(raw))), {})
        malformed = []
        encrypted = bytearray(raw)
        central = encrypted.index(b"PK\x01\x02")
        encrypted[6] |= 1
        encrypted[central + 8] |= 1
        malformed.append(bytes(encrypted))
        malformed.append(raw.replace(b"evidence.json", b"evidence\x00json"))
        malformed.append(raw[:-12])
        corrupted = bytearray(raw)
        corrupted[43] ^= 255
        malformed.append(bytes(corrupted))
        for kind in (stat.S_IFDIR, stat.S_IFIFO):
            entry = zipfile.ZipInfo("evidence.json")
            entry.create_system = 3
            entry.external_attr = (kind | 0o644) << 16
            malformed.append(evidence_zip({}, [(entry, b"{}")]))
        for archive in malformed:
            with self.subTest(size=len(archive)), self.assertRaises(Exception):
                validation.read_evidence(archive)

    def test_deadline_signal_and_git_subprocess_limits(self):
        with patch.object(validation.signal, "signal") as handler, \
                patch.object(validation.signal, "setitimer") as timer:
            with self.assertRaises(validation.LookupTimeout):
                with validation.lookup_deadline():
                    handler.call_args_list[0].args[1](0, None)
            self.assertEqual(timer.call_args_list[0].args, (validation.signal.ITIMER_REAL, 45))
            self.assertEqual(timer.call_args_list[-1].args, (validation.signal.ITIMER_REAL, 0))
        git = validation.Git(clock=lambda: 10, deadline=9)
        with patch.object(validation.subprocess, "run") as process, self.assertRaises(Exception):
            git.run("status")
        process.assert_not_called()
        git.deadline = 12
        with patch.object(validation.subprocess, "run", side_effect=subprocess.TimeoutExpired("git", 2)) as process:
            with self.assertRaises(Exception):
                git.run("status")
        self.assertEqual(process.call_args.kwargs["timeout"], 2)

    def test_api_window_and_truncation(self):
        records = [{"id": identifier} for identifier in range(20, 0, -1)]
        self.assertEqual(validation.api_list({"total_count": 200, "workflow_runs": records},
                                            "workflow_runs", 20, window=True), records)
        for payload in ({"total_count": True, "jobs": []}, {"total_count": 101, "jobs": records},
                        {"total_count": 2, "jobs": [{"id": 1}, {"id": 1}]}):
            with self.assertRaises(Exception):
                validation.api_list(payload, "jobs", 100)

    def test_api_https_redirect_no_token_forwarding_limits_and_clock(self):
        api = validation.ActionsAPI("owner/repo", "fixture", clock=lambda: 10, deadline=55)
        class Response(io.BytesIO):
            status = 200
            headers = {}
        requests = []
        def open_request(request, timeout):
            requests.append(request)
            self.assertEqual(timeout, 45)
            if len(requests) == 1:
                raise urllib.error.HTTPError(request.full_url, 302, "", {"Location": "https://storage.invalid/file"}, None)
            return Response(b"zip")
        with patch.object(api.opener, "open", side_effect=open_request):
            self.assertEqual(api.download(1), b"zip")
        self.assertIn("Authorization", requests[0].headers)
        self.assertNotIn("Authorization", requests[1].headers)
        for location in ("http://storage.invalid/file", "https://user:password@storage.invalid/file", "file:///tmp/x"):
            error = urllib.error.HTTPError("fixture", 302, "", {"Location": location}, None)
            with patch.object(api.opener, "open", side_effect=error), self.assertRaises(Exception):
                api.download(1)
        with patch.object(api.opener, "open", return_value=Response(b"x" * 65537)), self.assertRaises(Exception):
            api.download(1)
        response = Response(b"{}")
        response.headers = {"Link": "next"}
        with patch.object(api.opener, "open", return_value=response), self.assertRaises(Exception):
            api.get("/actions/runs/1/jobs")
        api.clock = lambda: 56
        with self.assertRaises(Exception):
            api.remaining()


if __name__ == "__main__":
    unittest.main()
