# analytictestcases/

```mermaid
flowchart LR
    A["Spring: x'' = -x<br/>x(0) = 1, x'(0) = 0"] --> B["Euler and RK4<br/>63 / 126 / 252 / 628 steps"]
    B --> C["CSV per run"]
    C --> D{"after one swing:<br/>x = 1, energy = 0.5?"}
    D -->|RK4| E["yes, even at 63 steps"]
    D -->|Euler| F["no: energy grows<br/>by √(1 + h²) per step"]
```
