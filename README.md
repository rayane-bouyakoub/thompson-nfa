# Thompson NFA Construction

This project implements **Thompson’s construction algorithm** in Java to transform regular expressions into **nondeterministic finite automata (NFA)**.  
It also generates a **GraphViz DOT file** and a **PNG visualization** of the resulting automaton.

## 📌 Features
- Supports standard regex operators:
  - `|` for union
  - `.` for concatenation
  - `*` for Kleene star (iteration)
  - `()` for grouping
- Builds the equivalent NFA step by step.
- Displays the set of states and transitions in the console.
- Exports the automaton structure into a **DOT file**.
- Converts the DOT file into a **PNG diagram** using GraphViz.

## ⚙️ Technologies
- **Java** (core logic, regex parsing, and NFA generation)
- **GraphViz** (for visualization via DOT → PNG)

## 📖 Author
- Project implemented as part of an assignment on **Theory of Programming Languages and Applications**