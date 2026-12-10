# How to write your equations

Each line in the sidebar is one of three things:

| Line | Looks like | Example |
|---|---|---|
| **Equation** | a derivative, alone on the left | `\ddot\theta = -\frac{g}{L}\sin\theta` |
| **Constant** | a name = a number | `g = 9.81` |
| **Starting value** | a name at time 0 = a number | `\theta(0) = 1`, `\dot\theta(0) = 0` |

Empty lines are fine.

## Equations

- Put **one derivative alone on the left**. Everything else goes on the right.
  - ✅ `x'' = -kx` ❌ `x'' + kx = 0`
- Write derivatives with primes or dots. They add up:
  - `x'` = `\dot x` → first derivative
  - `x''` = `\ddot x` = `\dot x'` → second derivative
  - `\dot{x}` and `\ddot{x}` work too
- One equation per variable.

## Constants and starting values

- The right side must be a number. These are fine: `0.5`, `-2`, `\frac{1}{2}`, `\pi`, `\sqrt{2}`.
- No variables on the right: ❌ `k = 2x`
- Starting values are at **t = 0** only: ❌ `x(2) = 1`

## Names

- **One letter is one name**: `xy` means x × y.
- Longer names need a subscript: `x_1`, `k_{12}`, `\omega_0`
- Greek letters: `\alpha \beta \gamma \delta \epsilon \zeta \eta \theta \iota \kappa \lambda \mu \nu \xi \rho \sigma \tau \phi \chi \psi \omega`
  and capitals `\Gamma \Delta \Theta \Lambda \Xi \Sigma \Phi \Psi \Omega`
- `\pi` is the number π. A plain `e` is a variable, so write `\exp(x)` for eˣ.

## Maths you can use

| | Write |
|---|---|
| add, subtract | `+ -` |
| multiply | `*`, `\cdot`, `\times`, or just put things side by side: `2x`, `x(y+1)` |
| divide | `/` or `\frac{top}{bottom}` |
| powers | `x^2`, `x^{10}`, `x^{-1}`. Use braces for anything longer than one character |
| roots | `\sqrt{x}` |
| brackets | `( )`, `{ }`, `\left( \right)` |
| functions | `\sin \cos \tan \sec \csc \cot \arcsin \arccos \arctan \sinh \cosh \tanh \exp \ln \log` |

`\ln` is the natural log; `\log` is base 10.

## Watch out

These are read differently from what you might expect, so add brackets:

| You write | It means | Write instead |
|---|---|---|
| `\sin x^2` | (sin x)² | `\sin(x^2)` |
| `\sin 2x` | sin(2) · x | `\sin(2x)` |
| `1/2x` | 1 / (2x) | `\frac{1}{2}x` |
| `x2` | an error | `2x` or `x_2` |

## Not supported yet

- Leibniz notation: `\frac{dx}{dt}`. Use `x'` or `\dot x`.
- A subscript after the dot's brace: `\dot{x}_1`. Use `\dot x_1`.
- More than one derivative on the left: `y' + z' = …`
- The derivative of an expression: `(x+y)'`
- Starting values at a time other than 0
- `\sqrt[3]{x}`, `|x|`, `\operatorname{…}`, `\frac12` without braces
- Scientific notation (`1e5`), sums, integrals
- Very long lines (over 1000 symbols)

If a line can't be read, the error points to the exact spot. Check it against this page.
