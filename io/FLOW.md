# io/

```mermaid
flowchart LR
    A["Trajectory"] --> B["header: t, name1, name2, ..."]
    B --> C["one row per step<br/>%.6f, Locale.ROOT"]
    C --> D["file.csv"]
```
