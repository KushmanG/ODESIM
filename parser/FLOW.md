# parser/

```mermaid
flowchart TD
    P["parse()"] --> P1{"more than 1000 tokens?"}
    P1 -->|yes| X1["error: too long"]
    P1 -->|no| P2{"brackets balanced,<br/>same kind, not crossed?"}
    P2 -->|no| X2["error at the bracket"]
    P2 -->|yes| B["build(0, last before END)"]

    B --> L0{"lo > hi?"}
    L0 -->|yes| X3["Expected an expression"]
    L0 -->|no| L1{"lo == hi?"}
    L1 -->|yes| LEAF["NUM → Num · NAME → Var · pi, e → Num<br/>else error"]
    L1 -->|no| L2{"+ or − at depth 0?<br/>(rightmost, not unary)"}
    L2 -->|yes| S["BinOp(build left, op, build right)"]
    L2 -->|no| L3{"* or / at depth 0?<br/>(rightmost)"}
    L3 -->|yes| S
    L3 -->|no| L4{"implicit gap?<br/>piece ends | piece starts"}
    L4 -->|yes| S2["BinOp(left, *, right)"]
    L4 -->|no| L5{"− at lo?"}
    L5 -->|yes| NEG["Func(neg, build rest)"]
    L5 -->|no| L6{"^ at depth 0?<br/>(LEFTMOST)"}
    L6 -->|yes| S
    L6 -->|no| L7{"brackets wrap everything?"}
    L7 -->|yes| STRIP["build(lo+1, hi−1)"]
    L7 -->|no| L8{"command at lo?"}
    L8 -->|"dot / ddot"| DV["Var(name + primes)"]
    L8 -->|frac| FR["BinOp(top, /, bottom)"]
    L8 -->|function| FN["Func(name, build rest)"]
    L8 -->|no| X4["error"]
```
