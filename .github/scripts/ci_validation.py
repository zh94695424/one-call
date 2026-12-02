"""Same-job Surefire inventory validation for the S1 fast Java check."""

import argparse
from collections import Counter
import os
from pathlib import Path
import re
import sys
import time
import xml.etree.ElementTree as ET


UNIT_CLASSES = 145
UNIT_METHODS = 1304
TEST_METHOD = re.compile(r"@Test\s+(?:public\s+)?void\s+(\w+)\s*\(")
UNSUPPORTED_TEST = re.compile(
    r"@(?:[\w.]+\.)?(?:ParameterizedTest|RepeatedTest|TestFactory|TestTemplate|"
    r"Nested|Disabled\w*|Enabled\w*)\b"
)


class ValidationError(ValueError):
    pass


def source_inventory(source_root, expected_classes=UNIT_CLASSES, expected_methods=UNIT_METHODS):
    inventory = {}
    for path in sorted(source_root.rglob("*.java")):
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


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("command", choices=["unit-reports"])
    parser.parse_args(argv)
    try:
        started_ns = int(os.environ.get("CI_UNIT_STARTED_NS", "0"))
        classes, methods = validate_unit_reports(
            Path("backend/src/test/java"), Path("backend/target/surefire-reports"), started_ns
        )
    except (ValidationError, OSError, ValueError) as error:
        print(f"unit-reports: {error}", file=sys.stderr)
        return 1
    print(f"unit-reports: {classes} classes / {methods} methods; failures=0 errors=0 skipped=0")
    return 0


if __name__ == "__main__":
    sys.exit(main())
