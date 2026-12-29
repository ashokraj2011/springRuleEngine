# Implementation plan — pre-filter

## Agent brief

Add a pre-filter configuration to the ad-hoc `EvaluationRequest`, read collection items from `data.items`, sort and select them, then evaluate the rule against only the selected items. The implementation reuses the existing Spring MVC and service/evaluator flow, adds stable Java sorting and explicit boundary validation, and proves behavior with unit and API tests.

## Approach

Introduce a small pre-filter model and deterministic helper so sorting, selection, tie handling, missing-value placement, and limit validation remain independent of rule matching. `RuleService.evaluateAdHoc` will apply the helper before `RuleEvaluator.evaluate`, preserving existing evaluation behavior when no pre-filter is configured.

## Affected surfaces

The implementation touches the ad-hoc request contract, service orchestration, a deterministic selection helper, and JUnit coverage. No manifest or supporting configuration change is planned.

| Surface | Change | Serves |
|---|---|---|
| `src/main/java/com/ruleengine/model/EvaluationRequest.java` | Add optional pre-filter configuration fields while retaining the existing rule, data, and trace contract. | `PRE-FILTER:REQ-001` |
| `src/main/java/com/ruleengine/model/PreFilter.java` | Add sort attribute, direction, and N configuration. | `PRE-FILTER:REQ-001`, `PRE-FILTER:REQ-002`, `PRE-FILTER:REQ-004` |
| `src/main/java/com/ruleengine/engine/PreFilter.java` | Sort `data.items`, preserve ties, place missing values last, and select first or last N items. | `PRE-FILTER:REQ-002`, `PRE-FILTER:REQ-003`, `PRE-FILTER:REQ-004`, `PRE-FILTER:AC-002` |
| `src/main/java/com/ruleengine/service/RuleService.java` | Apply pre-filtering before ad-hoc rule evaluation. | `PRE-FILTER:REQ-001` |
| `src/main/java/com/ruleengine/api/RuleController.java` | Keep the existing `/api/evaluate` endpoint and pass the expanded request model through it. | `PRE-FILTER:REQ-001` |
| `src/test/java/com/ruleengine/PreFilterTest.java` | Add unit coverage for sorting, selection, boundaries, ties, missing values, and negative limits. | `PRE-FILTER:AC-001` |
| `src/test/java/com/ruleengine/RuleEngineApiTest.java` | Add API coverage for pre-filter-to-rule-evaluation integration and zero-item behavior. | `PRE-FILTER:AC-001`, `PRE-FILTER:AC-002` |

## Sequencing

1. Add the pre-filter request model and deterministic helper.
2. Extend `RuleService.evaluateAdHoc` to apply the helper before evaluation.
3. Add unit and API tests covering the full clause set.
4. Run the Maven suite and the governed prepublish check.

## Test strategy

All verification uses Maven/JUnit and inherits the Specification's test methods. Unit tests prove sorting and boundary logic; API tests prove that selected items reach rule evaluation.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `PRE-FILTER:AC-001` | - | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Unit and API tests observe ascending/descending first/last selection, ties, missing values, negative limits, and integration |
| `PRE-FILTER:AC-002` | - | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | N zero produces an empty subset and rule evaluation receives no item |
| `PRE-FILTER:REQ-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | The existing evaluation endpoint accepts pre-filter configuration and applies it before evaluation |
| `PRE-FILTER:REQ-002` | `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java` | modified | The helper returns the configured first or last N items in sort order |
| `PRE-FILTER:REQ-003` | `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java` | modified | Equal values remain in input order and missing values sort after present values |
| `PRE-FILTER:REQ-004` | `src/main/java/com/ruleengine/model/PreFilter.java`, `src/main/java/com/ruleengine/engine/PreFilter.java` | `src/test/java/com/ruleengine/PreFilterTest.java`, `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Negative N is rejected before rule evaluation starts |

## Correctness properties

| Property | Validates | Kind | Input domain | Function | Invariant |
|---|---|---|---|---|---|
| P1 | `PRE-FILTER:REQ-002` | property | collections of comparable values and integers N greater than or equal to zero | `PreFilter.apply` | selected size is zero for N zero, otherwise min(N, collection size); selected items are in configured first/last sort order |
| P2 | `PRE-FILTER:REQ-003` | property | collections containing equal, null, and missing sort values | `PreFilter.apply` | equal values preserve input order and null or missing values follow present values |
| P3 | `PRE-FILTER:REQ-004` | property | integers N less than zero | `PreFilter.apply` | every negative N rejects pre-filter construction or execution before rule evaluation |
| P4 | `PRE-FILTER:AC-002` | example: N zero has one exact boundary outcome | collection of at least one item and N zero | `PreFilter.apply` | the returned selection is empty and rule evaluation receives no items |

## Independent check

```sflow-holdout
{"target": "junit5", "source": "src/main/java/com/ruleengine/engine/PreFilter.java", "function": "PreFilter.apply"}
```

## Verification contracts

| Criterion | Slot | Method | Witness | Role | Required assurance |
|---|---|---|---|---|---|
| `PRE-FILTER:AC-001` | unit-and-api | test | `src/test/java/com/ruleengine/PreFilterTest.java` | primary | module-observed |
| `PRE-FILTER:AC-001` | api-integration | test | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | supporting | exact-local-observed |
| `PRE-FILTER:AC-002` | zero-limit | test | `src/test/java/com/ruleengine/PreFilterTest.java` | primary | module-observed |

## Supporting files

None.

## Prior lessons addressed

- **K-9472f545b434:** The API and unit tests will validate the selected item identity and data shape before rule evaluation.
- **K-cbbec83e8cd6:** The plan retains the existing `EvaluationRequest` fields and adds an optional pre-filter field, preserving legacy JSON binding.
- **K-045c90614e8b:** `PRE-FILTER:REQ-004` and `PRE-FILTER:AC-002` have exact N negative, zero, and positive boundary tests.

## Constitution articles

None: this Story pinned no constitution.

## Risks and rollback

The main risks are comparator failures on mixed value types, unstable ties, applying pre-filtering outside `data.items`, and accidentally evaluating the original collection. Tests detect each risk through exact unit/API assertions. Rollback is a revert of the new model/helper and request/service wiring; existing `/api/evaluate` behavior remains available when no pre-filter is configured.

<!-- singularity-flow:inputs:start -->

# Approved phase inputs

## Approved phase input: specification

<!-- source=.sflow-state/artifacts/specification/spec.md sha256=8ae15561f513d35dc1d8b77fea4544eaf34f98647900ebad4fbf21a765b4558e status=captured projection=approved-summary representation-sha256=sha256:6ba9339234132807a652810c23dba7fa8c9f60f0b7ea97122e774fd582c522a0 brief-sha256=6ba9339234132807a652810c23dba7fa8c9f60f0b7ea97122e774fd582c522a0 expansion=sfref:v1:story:pre-filter:f36583243906b7b2715e5381133f1ae8c6351489d6bf98218e45a20cd7378446 -->

# Approved agent brief — Specification

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `pre-filter`
- Producer: `specification` generation 1
- Consumer: `planning`
- Source: `.sflow-state/artifacts/specification/spec.md`
- Source SHA-256: `8ae15561f513d35dc1d8b77fea4544eaf34f98647900ebad4fbf21a765b4558e`

## Summary from “Agent brief”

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

## Non-functional requirements

None: this change defines functional selection behavior and does not establish a measurable latency, throughput, availability, accessibility, privacy, or retention requirement.

## Assumptions

- Sortable values are mutually comparable for the configured attribute.
- The pre-filter returns items in their selected sort order to rule evaluation.
- A collection with fewer than N items selects all items after sorting.

## Out of scope

- A graphical or command-line interface for configuring pre-filter parameters.
- Persistence or migration of existing rule definitions.
- Sorting or filtering changes unrelated to pre-rule-evaluation item selection.
- Introducing a separate public interface outside the rule-evaluation configuration or DSL.

> Exact source expansion: `sfref:v1:story:pre-filter:f36583243906b7b2715e5381133f1ae8c6351489d6bf98218e45a20cd7378446`. Use `singularity-flow show sfref:v1:story:pre-filter:f36583243906b7b2715e5381133f1ae8c6351489d6bf98218e45a20cd7378446 --section "<heading>"` only when exact wording is needed.

<!-- singularity-flow:inputs:end -->

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Where should pre-filtering operate in the existing rule API? The approved specification requires a pre-filter step before rule evaluation, but the code currently supports one request at a time and batch rule evaluation over one data map. _(version 1)_
  - **Answer:** Add pre-filter configuration to EvaluationRequest and apply it to a collection in the request data
- **Q-002:** To make the collection shape concrete in the plan, which location in EvaluationRequest.data should contain the items to pre-filter? _(version 1)_
  - **Answer:** Use data.items as the collection
<!-- singularity-flow:planning-clarifications:end -->
