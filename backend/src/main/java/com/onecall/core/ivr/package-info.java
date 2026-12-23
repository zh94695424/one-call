@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {"subject_number::outbound-task-binding-display", "subject_number::ivr-subject-identity", "entitlement_metering::ivr-call-usage-reservation", "activation_consent::outbound-task-activation-lock", "activation_consent::ivr-activation-confirmation", "entitlement_metering::ivr-activation-trial", "entitlement_metering", "evidence", "operations_iam::operations-subject-read"})
package com.onecall.core.ivr;
