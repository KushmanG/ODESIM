# tokenizer/

```mermaid
flowchart TD
    A["next char c"] --> B{"what is c?"}
    B -->|space| A
    B -->|"digit or ."| N["read the whole number<br/>2nd '.' → MalformedNumber"] --> T
    B -->|letter| L["ONE letter = one name<br/>then _sub? then ' primes glued on"] --> T
    B -->|"\"| C{"command name?"}
    C -->|"function: sin cos ..."| T
    C -->|"Greek: theta ..."| G["NAME (+ subscript, primes)"] --> T
    C -->|"frac dot ddot pi e"| T
    C -->|"cdot / times"| S["STAR"] --> T
    C -->|"left( / right)"| P["plain bracket"] --> T
    C -->|"quad , ; ..."| A
    C -->|"unknown"| E1["InvalidCommand"]
    C -->|"nothing after \"| E2["DanglingBackslash"]
    B -->|"+ - * / ^ = ( ) { } '"| T["add token (kind, text, col)"]
    B -->|anything else| E3["UnexpectedCharacter"]
    T --> A
    A -->|end of string| Z["add END"]
```
