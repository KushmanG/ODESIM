# core/

```mermaid
flowchart LR
    A["ODESystem<br/>y0: name → start value<br/>f: (t, y) → dy/dt"] -->|"Integrator.solve(sys, tEnd, steps)"| B["Trajectory<br/>names, t[k], y[k][i]"]
    B --> C["getVarHistory(name)<br/>one variable over time"]
    B --> D["getPhaseAtStep(k)<br/>every variable at step k"]
```
