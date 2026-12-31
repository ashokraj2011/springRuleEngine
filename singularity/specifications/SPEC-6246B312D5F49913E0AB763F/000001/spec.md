# Pre-filter records before evaluation

## Outcome
Callers can restrict which records are considered for rule evaluation using a separate condition. Existing callers that do not supply a pre-filter retain their current behavior.

## Actors
- API caller: supplies records and a rule for evaluation.
- Rule recipient: uses the returned evaluation results.

## User scenarios
1. A caller supplies records, a rule and a pre-filter; the service evaluates the rule for the records selected under the filtering and selection rules and returns their results.
2. A caller omits the pre-filter and receives the existing filtered-evaluation behavior.

## Scope
In scope: predicate-based pre-filtering of records for rule evaluation. Out of scope: changing rule matching, rule persistence, or any existing endpoint other than `POST /api/evaluate/filtered`.

## Requirements
`POST /api/evaluate/filtered` SHALL accept an optional request field `preFilter` separate from `rule.condition`. [SPEC-6246B312D5F49913E0AB763F:REQ-001]

A supplied non-null `preFilter` SHALL use the existing `ConditionNode` format, validation rules and condition-matching semantics. [SPEC-6246B312D5F49913E0AB763F:REQ-002]

The service SHALL apply `preFilter` to `records` before validating sort values, sorting and selecting up to `n` records, and SHALL evaluate the rule independently for each selected record. [SPEC-6246B312D5F49913E0AB763F:REQ-003]

WHEN no record survives the pre-filter, the service SHALL return HTTP 200 with an empty array after validating the request and rule. [SPEC-6246B312D5F49913E0AB763F:REQ-004]

The service SHALL reject an invalid `preFilter` with HTTP 400 without evaluating the rule. [SPEC-6246B312D5F49913E0AB763F:REQ-005]

Existing validation of `rule`, non-empty `records`, `sortOrder`, `selectionEnd` and positive `n` SHALL continue to apply. [SPEC-6246B312D5F49913E0AB763F:REQ-006]

An omitted or null `preFilter` SHALL leave all records eligible for the existing sorting and selection behavior. [SPEC-6246B312D5F49913E0AB763F:REQ-007]

For eligible records, existing sort order, input-order tie handling, selection, rule outputs and `includeTrace` behavior SHALL remain unchanged. [SPEC-6246B312D5F49913E0AB763F:REQ-008]

Only `POST /api/evaluate/filtered` SHALL accept `preFilter` for this feature; existing other evaluation endpoints SHALL retain their current behavior. [SPEC-6246B312D5F49913E0AB763F:REQ-009]

## Acceptance
Using `POST /api/evaluate/filtered` with `{"rule":{"name":"r","sortField":"score","condition":{"field":"pass","operator":"EQUALS","value":true},"onMatch":{"id":"${id}"},"onNoMatch":{"id":"${id}"}},"records":[{"id":"a","score":1,"active":false,"pass":true},{"id":"b","score":2,"active":true,"pass":false},{"id":"c","score":3,"active":true,"pass":true}],"sortOrder":"ASC","selectionEnd":"FIRST","n":2,"includeTrace":false,"preFilter":{"field":"active","operator":"EQUALS","value":true}}` returns HTTP 200 and two results, with `output.id` values `b`, `c` and `matched` values `false`, `true`, respectively. [SPEC-6246B312D5F49913E0AB763F:AC-001]

Using the request in AC-001 with `n` set to 5 and `preFilter` set to `{"field":"score","operator":"GT","value":1}` returns HTTP 200 with results for `b` and `c`. [SPEC-6246B312D5F49913E0AB763F:AC-002]

Using the request in AC-001 with `records` set to `[{"id":"a","score":1,"active":false,"pass":true}]` returns HTTP 200 and `[]`. [SPEC-6246B312D5F49913E0AB763F:AC-003]

Using the request in AC-001 with `preFilter` set to `{"field":"score","operator":"BETWEEN","value":5}` returns HTTP 400. [SPEC-6246B312D5F49913E0AB763F:AC-004]

Using the request in AC-001 with `records` set to `[]`, or with `n` set to 0, or with `n` omitted, returns HTTP 400 in each case. [SPEC-6246B312D5F49913E0AB763F:AC-005]

Using the request in AC-001 with `preFilter` omitted, or with `preFilter` set to null, returns HTTP 200 with results for `a` and `b` in that order. [SPEC-6246B312D5F49913E0AB763F:AC-006]

Using the request in AC-001 with `records` set to `[{"id":"a","score":1,"active":true,"pass":true},{"id":"b","score":1,"active":true,"pass":false}]` and `n` set to 5 returns results for `a` and `b` in that order, with no `trace` fields. [SPEC-6246B312D5F49913E0AB763F:AC-007]

Using the request in AC-001 with `preFilter` omitted and `records` set to `[{"id":"a","score":1,"active":true,"pass":true},{"id":"b","active":true,"pass":true}]` returns HTTP 400. [SPEC-6246B312D5F49913E0AB763F:AC-008]

`POST /api/evaluate` with `{"rule":{"name":"r","condition":{"field":"pass","operator":"EQUALS","value":true}},"data":{"pass":true},"includeTrace":false}` returns HTTP 200 with `matched` equal to `true`. [SPEC-6246B312D5F49913E0AB763F:AC-009]

## Decisions and open questions

- GAP-001: Support the existing `ConditionNode` condition language.
- GAP-002: Filter first, then validate sort values, sort and select.
- GAP-003: Return HTTP 200 with an empty result array.
- GAP-004: Treat null and omission alike.
- GAP-005: Support pre-filtering only through the existing filtered ad-hoc endpoint.