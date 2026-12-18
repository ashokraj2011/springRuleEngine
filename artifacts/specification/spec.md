# Specification — group-us

## Agent brief

Extend rule evaluation to handle entity namespaces represented by JSON arrays. Evaluate conditions within an evaluation group against the same entity row, preserving row-wise behavior and metadata keys. Support the nested logical rule grammar shown in the confirmed examples. No result serialization format or integration beyond rule evaluation is specified.

## Actors

- Rule-evaluation caller: supplies the rule and namespace data to be evaluated.
- Rule engine: evaluates rule conditions against the supplied data.

## User scenarios

### S1 — Evaluate grouped conditions over multiple entity rows

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** A rule has conditions for a customer and for multiple accounts in an `accounts` namespace. The namespace data is supplied as JSON and is an array of entity rows.

- **Given** a nested rule using `AND`/`OR`, field descriptors (`name`, `namespace`, and `datasource`), operators such as `gte`, `equal_to`, and `gt`, and account conditions marked with evaluation groups `"1"` and `"2"`  
  **When** the rule engine evaluates it against namespace data containing multiple rows  
  **Then** conditions in one evaluation group are evaluated against the same row of that namespace, without combining values from different rows to satisfy that group.

- **Given** namespace data whose entity rows carry their identifying keys as metadata  
  **When** the rule engine evaluates the rows  
  **Then** the evaluation remains row-wise and the identifying keys remain available as metadata associated with their rows.

### S2 — Verify rule grammar with functional tests

**Priority:** P1  
**Actor:** Rule-evaluation caller  
**Context:** The project is tested with Maven.

- **Given** the confirmed nested rule and corresponding JSON namespace data  
  **When** the Maven test suite runs the rule-grammar functional test  
  **Then** the test verifies grouped, row-wise evaluation against the supplied data.

## Failure and empty states

- **Empty:** Behavior for an empty namespace array is not specified by the Story.
- **Failure:** Behavior for malformed rules, missing fields, or unavailable data is not specified by the Story.
- **Partial:** No partial-evaluation behavior is specified by the Story.

## Scenario coverage

| Clause | Scenario | Outcome |
|---|---|---|
| `GROUP-US:REQ-001` | S1 | success |
| `GROUP-US:REQ-002` | S1 | success |
| `GROUP-US:REQ-003` | S1 | success |
| `GROUP-US:AC-001` | S2 | success |

## Permissions

Not applicable: the Story describes rule evaluation and does not specify authorization.

## Boundary conditions

The Story sets no size, count, timing, or other numeric limits. Empty arrays and malformed or incomplete inputs are unspecified.

## Requirements

- The rule-evaluation input supports nested `AND`/`OR` terms whose conditions identify a field by name, namespace, and datasource, and provide an operator and comparison value. *(S1)* [GROUP-US:REQ-001]
- Namespace data supplied as JSON arrays is evaluated row-wise; each condition sharing an evaluation-group value within a namespace is matched against the same entity row, not values combined across rows. *(S1)* [GROUP-US:REQ-002]
- Entity identifying keys are retained as metadata associated with their namespace rows during evaluation. *(S1)* [GROUP-US:REQ-003]
- Maven tests include a functional test using a rule and data in the confirmed grammar and shape, verifying grouped row-wise evaluation. *(S2)* [GROUP-US:AC-001] [scope:SRI-e2761826092c]

## Executable rules

None: the Story defines rule-evaluation behavior and a functional-test obligation, but no standalone mathematical invariant independent of the rule engine's evaluation contract.

## Verification intent

| Clause | Methods | Criterion |
|---|---|---|
| `GROUP-US:REQ-001` | test | - |
| `GROUP-US:REQ-002` | test | - |
| `GROUP-US:REQ-003` | test | - |
| `GROUP-US:AC-001` | test | `GROUP-US:AC-001` |

## Non-functional requirements

None: the Story specifies no non-functional target.

## Constitution articles

None: this Story pinned no constitution.

## Assumptions

- Rule and namespace data are provided to the rule engine; the Story does not define a transport or public integration.
- Evaluation-group identifiers associate conditions that must use the same namespace row. This reflects the supplied `"1"` and `"2"` examples; other grouping conventions are not specified.
- The result format is intentionally unspecified, as requested in clarification.

## Out of scope

- Defining an evaluation-result serialization format.
- Specifying behavior for invalid/missing fields, empty arrays, partial evaluation, or unavailable data.
- Adding a user interface, transport endpoint, or integration not present in the pinned request.

## Sources

- Pinned Story request and acceptance criterion in `.sflow-state/source.json`.
- Clarification answers recorded for specification generation 1.

<!-- singularity-flow:planning-clarifications:start -->
## Planning clarifications

> Answers people gave during `planning` (through version 1), recorded with `clarification record`. SFlow writes this block; a new answer is a new clarification, never an edit here.

- **Q-001:** Should implementation extend the existing POST /api/evaluate request to accept your new op/terms + field-object grammar while retaining the existing logic/conditions + string-path grammar? _(version 1)_
  - **Answer:** Extend the existing POST /api/evaluate request to accept the new op/terms grammar.
- **Q-002:** In the example, field descriptors name datasource values but the JSON data is grouped by namespace. Should namespace alone select the array (datasource is descriptive metadata), or should data also be partitioned/selected by datasource? _(version 1)_
  - **Answer:** Yes; namespace selects the array and datasource is descriptive metadata, as in the recommended default.
- **Q-003:** Given the request is to check whether an account meets the conditions, what should make an evaluation group pass? _(version 1)_
  - **Answer:** At least one matching row in that namespace satisfies all predicates assigned to the evaluation group; distinct groups evaluate independently.
<!-- singularity-flow:planning-clarifications:end -->
