# dec-27 — evaluation groups (copy) (copy) (copy) (copy)

- Source: manual
- Story points: 0

## Description

I want to add evaluation group based rule evaluation. For example say a customer has multiple accounts and i want to check an account has balance more than 100 and status is active .Now the data will be ordered pair of tuples of these 3 attributes ,rule engine has to evaluvate it row wise .Customerid and account number will form the primary key in this case .It might be different in other places .The data should contains they keys also as metadata
data will come in json and as array for that namespace ,namespace menas entity
Rule json
{
  "op": "AND",
  "terms": [
    {
      "field": {
        "name": "account_type",
        "namespace": "accounts",
        "datasource": "CASGraphQL",
        "evaluation_group": "1"
      },
      "operator": "equal_to",
      "value": "BROKERAGE"
    },
    {
      "field": {
        "name": "balance",
        "namespace": "accounts",
        "datasource": "CASGraphQL",
        "evaluation_group": "1"
      },
      "operator": "gt",
      "value": 10000
    },
    {
      "field": {
        "name": "status",
        "namespace": "accounts",
        "datasource": "CASGraphQL",
        "evaluation_group": "1"
      },
      "operator": "equal_to",
      "value": "ACTIVE"
    }
  ]
}

Data :
{
  "accounts": [
    {
      "account_number": "ACC001",
      "account_type": "BROKERAGE",
      "balances": {
        "total": 25000,
        "available": 15000,
        "pending": 10000
      },
      "features": [
        "MARGIN",
        "OPTIONS",
        "DIRECT_DEPOSIT"
      ]
    }
  ]
}

## Scope

- in: []
- out: []

## Acceptance criteria

- Maven tests and create functional tests based on a rule grammar

## Subtasks

_None._
