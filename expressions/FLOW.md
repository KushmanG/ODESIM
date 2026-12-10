# expressions/

```mermaid
flowchart TD
    R["BinOp −"] --> A["BinOp *"]
    R --> B["BinOp *"]
    A --> C["Func neg"] --> D["BinOp /"] --> E["Var g"]
    D --> F["Var L"]
    A --> G["Func sin"] --> H["Var theta"]
    B --> I["Var gamma"]
    B --> J["Var theta'"]
```
