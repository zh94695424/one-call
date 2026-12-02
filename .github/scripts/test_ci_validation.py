"""Offline report rejection fixtures and S1 independence/lock contracts."""

from contextlib import redirect_stderr, redirect_stdout
import io
import os
from pathlib import Path
import re
import socket
import tempfile
import time
import unittest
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
        with self.assertRaisesRegex(validation.ValidationError, "expected 145/1304"):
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
        with patch.object(validation, "validate_unit_reports", return_value=(145, 1304)):
            with redirect_stdout(io.StringIO()) as output:
                self.assertEqual(validation.main(["unit-reports"]), 0)
            self.assertIn("145 classes / 1304 methods", output.getvalue())


class WorkflowContractTests(OfflineTests):
    def setUp(self):
        super().setUp()
        self.workflow = (Path(__file__).resolve().parents[1] / "workflows/ci.yml").read_text()
        self.header, jobs = self.workflow.split("\njobs:\n", 1)
        pieces = re.split(r"^  ([a-z][a-z-]*):\n", jobs, flags=re.MULTILINE)
        self.jobs = dict(zip(pieces[1::2], pieces[2::2]))

    def test_exact_s1_jobs(self):
        self.assertEqual(set(self.jobs), {"fast-java", "fast-contracts", "full-runtime"})

    def test_fast_failure_does_not_suppress_full_or_hide_fast_failure(self):
        for job in self.jobs.values():
            self.assertNotRegex(job, r"(?m)^    (?:needs|if|continue-on-error):")
        self.assertNotIn("\nconcurrency:", self.header)

    def test_burst_candidates_share_only_full_pr_ref_lock(self):
        expected = (
            "    concurrency:\n"
            "      group: ci-full-${{ github.workflow }}-${{ github.event.pull_request.number || github.ref }}\n"
            "      cancel-in-progress: true\n"
        )
        self.assertIn(expected, self.jobs["full-runtime"])
        for name in ("fast-java", "fast-contracts"):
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


if __name__ == "__main__":
    unittest.main()
