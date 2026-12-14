@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"subject_number::outbound-task-binding-display", "activation_consent::outbound-task-activation-lock", "entitlement_metering", "evidence", "operations_iam::operations-subject-read"})
package com.onecall.core.ivr;
