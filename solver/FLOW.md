# solver/

```mermaid
flowchart TD
    A["solve(sys, tEnd, steps)"] --> B["h = tEnd / steps<br/>t[0] = 0, y[0] = y0"]
    B --> C{"k < steps?"}
    C -->|yes| D{"which integrator?"}
    D -->|Euler| E["y += h · f(t, y)"]
    D -->|RK2 midpoint| F["peek half a step,<br/>use the slope there"]
    D -->|RK4| G["4 slopes k1..k4,<br/>weights 1 2 2 1"]
    E --> H["t[k+1] = t[k] + h<br/>store y[k+1]"]
    F --> H
    G --> H
    H --> C
    C -->|no| I["Trajectory(names, t, y)"]
```
