# Personal opinion on the modeling approach (Task 6)

## Experience with the language (Maude)

This was my first time using Maude. The syntax is a bit difficult to start with, but makes sense after getting accustomed to it. I am not a big fan of ending every statement with a space and a period. More complex equations and rules can be difficult to read. The convention of naming variables with capital letters, similar to Prolog, gets a bit confusing and hard to read.

## Experience with the tools

To write the specification I used JetBrains IntelliJ IDEA, without any plugin or syntax checking support, so writing the specification was not ideal.

To run the Maude checks, I downloaded Maude 3.5.1 for macOS from the official GitHub page.

A dedicated plugin with syntax checking and with the ability to run the Maude checks would have made the experience better.

## Methodology

Writing a formal model forced me to make decisions that the assignment text leaves open, such as when a nurse alert ends or what happens when a sensor fails. Model checking is useful for validating these decisions, but a `true` result can be misleading: during the work, a missing variable declaration made Maude skip equations and the checks passed without testing anything. 

I would therefore also check that each dangerous situation can actually occur. The model also has to stay small, so it helped to split it into one module per monitor.

## Usage in practice

I believe this approach of specifying and verifying models is useful in practice, though it has some requirements and limitations. Firstly, the specification must be written correctly, and capture the system we are describing truthfully and completely. Secondly, when we have too complex of a system, the specification and its rules, conditions etc. might take a non-trivial time to verify, using the Maude verifier. We also must decide if the results of the verification are trustworthy, or whether they require further handling and validation.

With LLM tooling, some of these concerns could be reduced, since it can help draft and review a specification, but the result still has to be checked with Maude and by a person. I could imagine inclusion of Maude into some enterprise-level software engineering workflow.

## Usage scenarios to consider

- **Design validation:** the most useful scenario. `search` and the model checker show behavior that is easy to miss when only reading a design.
- **Requirements capture:** writing the model exposes missing and ambiguous requirements. It cannot tell whether the requirements themselves are right; that needs domain experts, such as doctors.
- **Precise documentation:** the model states thresholds and reactions exactly and can be executed. It is hard to read for people who do not know Maude, so it should accompany a plain-language description, not replace it.