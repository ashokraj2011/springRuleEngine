# Specification - pre-filter

## Agent brief

The Spring Rule Engine needs a pre-filter step in its rule-evaluation configuration or DSL. A developer can select a configurable sort attribute and direction, take the first or last N items, and evaluate rules only against that selected subset. The selected items preserve stable ordering for equal sort values, null or missing sort values are placed deterministically at the end, and invalid negative limits are rejected.

## Actors

- **Developer:** Configures pre-filtering and invokes rule evaluation.
- **Rule evaluation process:** Applies the configured pre-filter before matching rules against item data.

## User scenarios

### S1 - Select the first N items before rule evaluation

**Priority:** P1
**Actor:** Developer
**Context:** A collection contains multiple items and the developer provides a sort attribute, ascending direction, and a positive N.

- **Given** the collection has items with comparable values for the configured sort attribute
  **When** the developer configures an ascending first-N pre-filter
  **Then** rule evaluation receives only the N items with the lowest sort values, in the resulting sort order

### S2 - Select the last N items before rule evaluation

**Priority:** P1
**Actor:** Developer
**Context:** A collection contains items and the developer provides a sort attribute, descending direction, and a positive N.

- **Given** the collection has items with comparable values for the configured sort attribute
  **When** the developer configures a descending last-N pre-filter
  **Then** rule evaluation receives only the N items with the highest sort values, in the resulting sort order

### S3 - Handle a zero limit or missing sort values

**Priority:** P1
**Actor:** Developer
**Context:** The developer supplies a pre-filter limit of zero or includes items whose configured sort value is absent.

- **Given** the collection contains items and N is zero
  **When** rule evaluation is started
  **Then** no items are selected and rules are not evaluated against any item

- **Given** items have equal or missing configured sort values
  **When** the collection is sorted and selected
  **Then** equal values retain original input order and missing values are placed at the end deterministically

### S4 - Reject a negative limit

**Priority:** P1
**Actor:** Developer
**Context:** The developer supplies a negative pre-filter limit.

- **Given** rule evaluation configuration includes a negative N
  **When** the developer starts rule evaluation
  **Then** pre-filter validation rejects the configuration and rule evaluation does not start

## Failure and empty states

- **Empty:** An empty input collection produces an empty selected subset and no rule-evaluation items.
- **Failure:** A negative limit rejects configuration before rule evaluation starts.
- **Partial:** If N exceeds the collection size, all collection items remain eligible after sorting and are selected.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `PRE-FILTER:REQ-001` | S1 | success |
| `PRE-FILTER:REQ-001` | S2 | success |
| `PRE-FILTER:REQ-001` | S3 | boundary |
| `PRE-FILTER:REQ-001` | S4 | failure |
| `PRE-FILTER:REQ-002` | S1 | success |
| `PRE-FILTER:REQ-002` | S2 | success |
| `PRE-FILTER:REQ-003` | S3 | boundary |
| `PRE-FILTER:REQ-004` | S4 | failure |
| `PRE-FILTER:AC-001` | S1 | success |
| `PRE-FILTER:AC-001` | S2 | success |
| `PRE-FILTER:AC-001` | S3 | boundary |
| `PRE-FILTER:AC-001` | S4 | failure |
| `PRE-FILTER:AC-002` | S3 | boundary |

## Permissions

Not applicable: this Story defines library behavior and specifies no role-specific authorization.

## Boundary conditions

- `PRE-FILTER:REQ-004` — N must be a non-negative integer.
- `PRE-FILTER:AC-002` — N equals zero: select no items and do not evaluate rules.
- `PRE-FILTER:REQ-002` — N is positive: select at most N items.
- `PRE-FILTER:REQ-002` — N exceeds the collection size: select every item after sorting.
- `PRE-FILTER:REQ-003` — Equal sort values retain their original input order.
- `PRE-FILTER:REQ-003` — Null or missing sort values are placed at the end deterministically.
- `PRE-FILTER:REQ-004` — Negative N: reject the pre-filter configuration before rule evaluation starts.

## Requirements

- The rule-evaluation configuration or DSL must support a pre-filter step that applies before rule evaluation and receives the configured sort attribute, direction, and limit. *(S1, S2, S3, S4)* [PRE-FILTER:REQ-001]
- The pre-filter must sort by the configured attribute in ascending or descending order and select the first or last N items according to the configured direction. *(S1, S2)* [PRE-FILTER:REQ-002]
- The pre-filter must handle equal and missing values deterministically: equal values retain input order, and null or missing values remain at the end. *(S3)* [PRE-FILTER:REQ-003] [scope:SRI-0da7196a213c]
- The pre-filter must reject negative N values before rule evaluation starts. *(S4)* [PRE-FILTER:REQ-004]

  For any: integer n less than 0
  Rule: rejected(n) == true

- When N is zero, the pre-filter must return no items and rule evaluation must receive no items. *(S3)* [PRE-FILTER:AC-002]

  For any: integer n equal to 0
  Rule: selectedCount(n) == 0

- Unit tests must cover ascending and descending sorting, first-N and last-N selection, limit boundaries, equal-value ties, missing values, negative limits, and integration with rule evaluation. [scope:SRI-302075ced360] *(S1, S2, S3, S4)* [PRE-FILTER:AC-001]

## Executable rules

- `PRE-FILTER:REQ-002`
- `PRE-FILTER:REQ-003`
- `PRE-FILTER:REQ-004`
- `PRE-FILTER:AC-002`

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `PRE-FILTER:REQ-001` | test | - |
| `PRE-FILTER:REQ-002` | test | - |
| `PRE-FILTER:REQ-003` | test | - |
| `PRE-FILTER:REQ-004` | test | - |
| `PRE-FILTER:AC-001` | test | `PRE-FILTER:AC-001` |
| `PRE-FILTER:AC-002` | test | `PRE-FILTER:AC-002` |

## Non-functional requirements

None: this change defines functional selection behavior and does not establish a measurable latency, throughput, availability, accessibility, privacy, or retention requirement.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- Sortable values are mutually comparable for the configured attribute.
- The pre-filter returns items in their selected sort order to rule evaluation.
- A collection with fewer than N items selects all items after sorting.

## Out of scope

- A graphical or command-line interface for configuring pre-filter parameters.
- Persistence or migration of existing rule definitions.
- Sorting or filtering changes unrelated to pre-rule-evaluation item selection.
- Introducing a separate public interface outside the rule-evaluation configuration or DSL.

## Upstream discrepancies

None.

## Sources

- Pinned Story `pre-filter`: "Introduce pre-filter"; unit tests are the existing acceptance criterion. [scope:SRI-302075ced360]
- Human clarification: configurable sort attribute and ascending/descending first/last-N selection.
- Human clarification: non-negative N, zero returns no items, missing values at the end deterministically. [scope:SRI-0da7196a213c]
- Human clarification: add pre-filter to the rule-evaluation configuration or DSL.
- Human clarification: unit-test sorting, first/last selection, boundaries, ties, and integration.
- Human clarification: equal sort values preserve original input order.
- Repository evidence: the existing Java rule evaluation model is implemented under `src/main/java/com/ruleengine/`; no supporting document is available.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Where should pre-filtering operate in the existing rule API? The approved specification requires a pre-filter step before rule evaluation, but the code currently supports one request at a time and batch rule evaluation over one data map. _(version 1)_
  - **Answer:** Add pre-filter configuration to EvaluationRequest and apply it to a collection in the request data
- **Q-002:** To make the collection shape concrete in the plan, which location in EvaluationRequest.data should contain the items to pre-filter? _(version 1)_
  - **Answer:** Use data.items as the collection
<!-- singularity-flow:planning-clarifications:end -->
