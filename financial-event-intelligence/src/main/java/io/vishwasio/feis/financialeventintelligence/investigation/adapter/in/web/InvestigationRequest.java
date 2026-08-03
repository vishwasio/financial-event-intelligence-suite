package io.vishwasio.feis.financialeventintelligence.investigation.adapter.in.web;

import io.vishwasio.feis.financialeventintelligence.investigation.SubjectType;

public record InvestigationRequest(SubjectType subjectType, String subjectReference) {
}
