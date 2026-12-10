# systemBuilder/

## buildLine

```mermaid
flowchart TD
    A["tokens of one line"] --> B{"how many '='?"}
    B -->|0| X1["error: no '='"]
    B -->|"more than 1"| X2["error: one '=' per line"]
    B -->|1| C["LHS = before '='<br/>RHS = after '='"]
    C --> D{"isEquation(LHS)?"}
    D -->|yes| EQ["Equation(var, order, parse RHS)"]
    D -->|no| E{"isConstant(LHS)?<br/>just one NAME, no primes"}
    E -->|yes| CO["Constant(name, eval RHS)"]
    E -->|no| F{"isInitial(LHS)?<br/>ends in ( 0 )"}
    F -->|yes| IN["Initial(var, order, eval RHS)"]
    F -->|no| X3["ParseException<br/>→ see ExpressionLimitations.md"]
```

## isEquation

```mermaid
flowchart TD
    S["order = 0, i = 0"] --> D{"token i is dot / ddot?"}
    D -->|dot| D1["order += 1, i++"] --> BR
    D -->|ddot| D2["order += 2, i++"] --> BR
    D -->|no| BR{"token i is { ?"}
    BR -->|yes| BR1{"next 2 tokens are<br/>NAME, } ?"}
    BR1 -->|no| X["ParseException"]
    BR1 -->|yes| B1
    BR -->|no| NM{"token i is NAME?"}
    NM -->|no| NO["not an equation"]
    NM -->|yes| B1["Block 1<br/>order += primes in NAME text<br/>var = text minus the primes"]
    B1 --> Q{"came through { ?"}
    Q -->|yes| B2["Block 2<br/>order += PRIME tokens after }"] --> END
    Q -->|no| END{"whole LHS used up?"}
    END -->|no| NO
    END -->|yes| O{"order > 0?"}
    O -->|no| NO
    O -->|yes| YES["Equation(var, order, ...)"]
```
