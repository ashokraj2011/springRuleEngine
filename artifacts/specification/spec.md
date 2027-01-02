# Specification — ashok-2701

## Agent brief

Callers configure an optional pre-filter on the existing rule-evaluation input. When present, it deterministically orders items by a selected attribute, preserving original input order for ties, selects the first or last N from that order, and supplies only those items to rule evaluation. Supported attribute types are those already supported by the evaluator. An omitted filter leaves evaluation unchanged. N = 0 selects no items; N greater than the available item count selects all available items. Invalid filter configuration is rejected before evaluation. Unit tests cover these behaviors.

## Actors

The caller of the existing rule-evaluation input supplies the optional filter configuration. No separate user role or authorization behavior is specified.

## User scenarios

### S1 — Evaluate rules using an ordered, limited set of items

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller has items and uses the existing rule-evaluation input.

- **Given** a valid pre-filter configuration with a selected attribute and first-or-last choice
  **When** the caller evaluates rules
  **Then** items are ordered deterministically by that attribute, ties retain original input order, and only the selected first or last N items are supplied to rule evaluation.

- **Given** an attribute value type supported by the existing evaluator
  **When** the caller orders items by that attribute
  **Then** the ordering uses the evaluator's existing support for that type.

### S2 — Preserve default behavior and handle row-count boundaries

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller may omit the optional pre-filter or configure N at a row-count boundary.

- **Given** no pre-filter configuration
  **When** the caller evaluates rules
  **Then** rule evaluation proceeds unchanged without pre-filtering.

- **Given** a valid pre-filter with N = 0, or N greater than the available item count
  **When** the caller evaluates rules
  **Then** respectively no items, or all available items, are supplied to rule evaluation.

### S3 — Reject invalid pre-filter configuration

**Priority:** P1
**Actor:** Caller of rule evaluation
**Context:** The caller supplies a pre-filter configuration that is invalid.

- **Given** an invalid pre-filter configuration, including an invalid N
  **When** the caller evaluates rules
  **Then** the configuration is rejected before rule evaluation.

## Failure and empty states

- **Empty:** N = 0 selects no items; if there are no available items, selecting a positive N supplies no items.
- **Failure:** Invalid pre-filter configuration is rejected before rule evaluation; the exact error representation is not specified.
- **Partial:** Not applicable: the filter either supplies selected items to rule evaluation or rejects invalid configuration before evaluation.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `ASHOK-2701:REQ-001` | S1 | success |
| `ASHOK-2701:REQ-002` | S1 | success |
| `ASHOK-2701:REQ-003` | S2 | success |
| `ASHOK-2701:REQ-004` | S3 | failure |
| `ASHOK-2701:REQ-005` | S2 | boundary |
| `ASHOK-2701:AC-001` | S1 | success |
| `ASHOK-2701:AC-001` | S2 | boundary |
| `ASHOK-2701:AC-001` | S3 | failure |

## Permissions

Not applicable: the pinned request specifies no roles, permissions, or authorization behavior.

## Boundary conditions

N is a non-negative integer. N = 0 selects no items. N greater than the available item count selects all available items. No upper limit for N is specified. Invalid N or other invalid filter configuration is rejected before rule evaluation; the exact error representation is unspecified.

## Requirements

- The optional pre-filter on the existing rule-evaluation input orders items by a selected attribute using attribute value types already supported by the evaluator; equal values retain original input order. *(S1)* [ASHOK-2701:REQ-001]
- Before rule evaluation, the filter selects the first or last N items from the ordered items and supplies only those selected items to evaluation. *(S1)* [ASHOK-2701:REQ-002]
- When the pre-filter is omitted, rule evaluation proceeds unchanged. *(S2)* [ASHOK-2701:REQ-003]
- Invalid pre-filter configuration, including invalid N, is rejected before rule evaluation. *(S3)* [ASHOK-2701:REQ-004]
- N = 0 selects no items, while N greater than the available item count selects all available items. *(S2)* [ASHOK-2701:REQ-005]
- Unit tests verify ordering and tie behavior, first/last selection before rule evaluation, omitted-filter behavior, N boundary behavior, and rejection of invalid configuration. *(S1, S2, S3)* [ASHOK-2701:AC-001] [scope:SRI-302075ced360]

## Executable rules

None: the public rule-evaluation function name and concrete input types are not established by the pinned request or recorded answers.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `ASHOK-2701:REQ-001` | test | - |
| `ASHOK-2701:REQ-002` | test | - |
| `ASHOK-2701:REQ-003` | test | - |
| `ASHOK-2701:REQ-004` | test | - |
| `ASHOK-2701:REQ-005` | test | - |
| `ASHOK-2701:AC-001` | test | `ASHOK-2701:AC-001` |

## Non-functional requirements

None: the pinned request and recorded answers specify no non-functional target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

The existing rule evaluator already defines which attribute value types can be ordered; this change uses those supported types without extending them.

## Out of scope

No new UI, endpoint, or separate rule-evaluation interface is specified. The request does not change rule semantics beyond selecting the items supplied for evaluation.

## Sources

Pinned Story source: `.sflow-state/source.json` (request and “- Unit tests” acceptance criterion).

Recorded clarifications: specification generation 1, answers Q-001 through Q-005 (existing evaluation input; deterministic ordering and first/last selection; omitted filter unchanged and invalid configuration rejected; supported evaluator attribute types and stable input-order ties; N boundary behavior).

No supporting documents were supplied.
