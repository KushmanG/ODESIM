# exceptions/

```mermaid
flowchart TD
    A["something went wrong"] --> B{"while reading the input?"}
    B -->|yes| P["ParseException<br/>(col, message)"]
    P --> P1["DanglingBackslash"]
    P --> P2["InvalidCommand"]
    P --> P3["MalformedNumber"]
    P --> P4["EmptySubscript / SubscriptNotClosed"]
    P --> P5["UnexpectedCharacter"]
    P --> P6["UnclosedBracket"]
    P --> P7["InvalidLimits (empty range)"]
    B -->|"no, while computing"| E["EvalException<br/>unknown variable / function"]
    A --> C{"my own code broke a rule?"}
    C -->|yes| I["IllegalArgumentException<br/>(a bug, user should never see it)"]
```
