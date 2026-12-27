# Personal opinion on the modeling approach (Task 5)

## Experience with the language (Alloy)

This was my first time using this modeling language (Alloy). It seems straightforward, with predictable syntax and functionality.
I used AI assistance to learn the language, which proved very effective, as I was able to grasp the nature of the language
quickly and use it for the assignment.

## Experience with the tools (Alloy Analyzer app for macOS)

The Alloy Analyzer app seems a bit dated, but it works and the GUI is easy to use and navigate. What I found interesting was that
the AI harness I was using (Claude Code), was able to use the command-line interface bundled with the app to run the analysis in the background, without me using the GUI.

## Methodology

In my experience, using abstract models to capture the real-world systems we are working on has worked rather well.
The ability to express relations, constraints, etc. is crucial when trying to enforce and monitor various real-world constraints like clearance levels, exclusive access, at most one flight per stand in a given slot, and so on.
I believe that in this age of AI, we are looking for better ways to make sure that the generated solutions, be it code, module design or even documentation, are correct. We need to verify and validate that the system satisfies all required constraints, invariants and so on.

## Usage in practice

I think that we won't be using these analyzers manually, but rather we will connect them to AI agents via MCPs, so that the agents can use them to verify the solutions they are generating. For example, an engineer prompts and directs their agent to generate a complex specification and model, for example in Alloy, and other engineers' agents will work in the context of this model. Then during testing, the analyzers can be used to give the engineers and other relevant people some insight into the state of the project.

We may be looking at the results of the analyses in some generated reports, so we can check whether the results make sense and are what was described in the beginning.

## Usage scenarios to consider

Validating the design of a complex system is a difficult task, but a much-needed one. As systems get more and more complex every year, and the rise of AI-assisted development is increasing the complexity and scale even more, it is crucial to make sure that the system does what was described and agreed upon during the design phases.

Managers and stakeholders do not care how the system works, they want to make sure that it does what they requested. Engineers can use these model verifiers to provide some evidence that the system works correctly.

I can also see this being useful for capturing requirements. Writing a requirement as a fact or an assertion forces us to say exactly what we mean, which plain text often leaves open. The analyzer can then help check consistency: if facts contradict each other, a `run` command finds no instance. It does not tell us that a requirement is missing or wrong, though. In my model, a passenger could not leave the terminal of the single entrance, and none of the assertions covered this. People still need to review whether the model says what was intended.

The analyzers will have to adapt to the growing demands and scale of real-life systems. Alloy has some limitations: it only checks instances up to a given scope, and verification can slow down very quickly for large, complex models.