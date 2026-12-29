# Spring Rule Engine

Spring Boot 3 (Java 21) service that evaluates a JSON rule definition against JSON data.

## Run
```
mvn spring-boot:run        # http://localhost:8080, Swagger UI at /swagger-ui.html
mvn test
```

## Evaluate a rule
`POST /api/evaluate`
```json
{
  "rule": {
    "name": "adult-vip",
    "condition": {
      "logic": "ALL",
      "conditions": [
        {"field": "customer.age", "operator": "GTE", "value": 18},
        {"field": "customer.tier", "operator": "IN", "value": ["gold", "platinum"]},
        {"logic": "NOT", "condition": {"field": "customer.blocked", "operator": "EQUALS", "value": true}}
      ]
    },
    "onMatch": {"message": "Hi ${customer.name}", "discount": 10},
    "onNoMatch": {"message": "not eligible"}
  },
  "data": {"customer": {"name": "Asha", "age": 30, "tier": "gold", "blocked": false}},
  "includeTrace": true
}
```
Response contains `matched`, resolved `output`, timing and a per-condition `trace`.

## Evaluate filtered records
`POST /api/evaluate/filtered` evaluates a rule for the selected records after sorting by the rule's `sortField`.
The request supplies `records`, `sortOrder` (`ASC` or `DESC`), `selectionEnd` (`FIRST` or `LAST`), and a positive `n`.
Equal sort values retain input order; missing, null, or unorderable sort values reject the request. If `n` exceeds
the record count, all available records are selected. The response is an array with one evaluation result per record.

## Rule format
- Groups: `logic` = `ALL`/`AND`, `ANY`/`OR`, `NOT` with `conditions` (or `condition` for NOT). Nest freely.
- Leaves: `field`, `operator`, `value` (or `valueField` to compare with another field), optional `caseSensitive`.
- Field paths: `a.b.c`, `list[0].x`, `list[*].x` (wildcard), `$.a.b`.
- Operators (see `GET /api/operators`): EQUALS, NOT_EQUALS, GT/GTE/LT/LTE, BETWEEN, CONTAINS, NOT_CONTAINS, STARTS_WITH, ENDS_WITH, MATCHES_REGEX, IN, NOT_IN, CONTAINS_ALL, CONTAINS_ANY, SIZE_EQUALS/GT/LT, EXISTS, NOT_EXISTS, IS_NULL, IS_NOT_NULL, IS_EMPTY, IS_NOT_EMPTY. Numbers and ISO dates are compared by type.
- `onMatch` / `onNoMatch`: output templates; `${path}` placeholders are filled from the data.

## Other endpoints
- `POST /api/evaluate/batch` – many rules, priority ordered, optional `stopOnFirstMatch`
- `POST /api/rules/validate`
- CRUD on stored rules: `/api/rules`, `/api/rules/{id}`; evaluate with `POST /api/rules/{id}/evaluate` or `POST /api/rules/evaluate`
