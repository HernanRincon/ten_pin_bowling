# GitHub Copilot - General Project Instructions

## Project Description

This is a **Ten Pin Bowling** project - a Java application that calculates and manages bowling game scores using official ten pin bowling rules.

**Technology Stack:**
- Language: Java 25
- Build Manager: Gradle
- Testing: JUnit 5
- Utilities: Lombok, Apache Commons Lang3
- Architecture: MVC with specialized components

---

## Required Skills for GitHub Copilot

Please refer to the [SKILLS.md](./SKILLS.md) file for detailed developer profile and required competencies.

---

## General Development Principles

### Code Standards
- Use specific types instead of generic types when possible
- Prefer composition over inheritance
- Keep methods private when appropriate
- Use `final` for constants and classes that should not be inherited
- Strings and constants in UPPER_SNAKE_CASE

### Testing Requirements
- Minimum 80% code coverage
- Unit tests in `src/test/java`
- Use descriptive names: `testCaseDescription_WhenCondition_ThenExpected()`
- Organize tests with annotated Inner Classes (pattern already implemented)
- Validate boundary cases and happy path

### File Structure
```
src/
├── main/java/pinbowling/
│   ├── model/          # Domain entities
│   ├── calculator/     # Calculation logic
│   ├── mapper/         # Data mapping
│   ├── utils/          # Utilities and formatting
│   └── [main entry point]
└── test/java/pinbowling/
    └── [tests parallel to main]
```

---

## Specific Guidelines

### When Adding New Features
1. Define the interface/contract first
2. Implement business logic
3. Create tests before or simultaneously (TDD)
4. Refactor if necessary
5. Verify compliance with SOLID and Clean Code

### When Refactoring Code
1. Keep tests passing at all times
2. Search for code duplication
3. Extract methods if a function does multiple things
4. Review variable and method names
5. Apply design patterns if they benefit the architecture

### When Suggesting Changes
1. Justify the change using SOLID or Clean Code principles
2. Explain how it improves maintainability or readability
3. Provide concrete examples
4. Consider testing impact

---

## Formatting Rules

- **Indentation**: 4 spaces (or 1 tab if configured)
- **Line limit**: Preferably < 120 characters
- **Class name format**: PascalCase
- **Method/variable format**: camelCase
- **Constant format**: UPPER_SNAKE_CASE

---

## Useful Resources

- **SOLID Principles**: https://www.digitalocean.com/community/conceptual_articles/s-o-l-i-d-the-first-five-principles-of-object-oriented-design
- **Clean Code**: https://www.oreilly.com/library/view/clean-code-a/9780136083238/
- **Design Patterns**: https://refactoring.guru/design-patterns/java
- **Bowling Rules**: https://www.pba.com/rules

---

## Pre-Completion Checklist

Before completing any task, verify that:

- [ ] Code follows Clean Code principles
- [ ] Architecture respects MVC
- [ ] SOLID principles are met
- [ ] Architecture patterns were applied when appropriate
- [ ] Adequate tests are present
- [ ] No code duplication
- [ ] Names are descriptive
- [ ] Documentation is updated if necessary

