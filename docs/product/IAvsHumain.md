# What AI Can and Cannot Do — Complete Guide

The starting table — expanded

| What AI Does Well | What AI Cannot Do In Your Place |
|-------------------|----------------------------------|
| Define a technical concept precisely | Understand WHY you're using it in your specific context |
| Generate clean, compilable code | Defend the trade-offs you made under pressure |
| List best practices in the abstract | Navigate real legacy code with real constraints |
| Produce a plausible architecture on paper | Sense when an architecture is too complex for the team |
| Explain a known bug and its solution | Debug a problem you've never seen before |
| Write correct technical documentation | Have lived the consequence of a bad decision |
| Simulate a technical interview | Feel real stress and perform despite it |
| Know all available options | Know which one to choose in your specific situation |

---

## Part 1 — What AI Does Really Well

### 1. Restoring Codified Knowledge

Anything that has been written, documented, or discussed publicly — AI knows it well.

Concrete examples:

- "Explain the Spring bean lifecycle" → Precise, structured, complete answer
- "What's the difference between `@Component` and `@Bean`?" → Correct answer immediately
- "How does the Kafka consumer group protocol work?" → Solid explanation

**Why it excels here:** It has ingested millions of pages of documentation, articles, Stack Overflow posts, and technical books. For well-documented concepts, it's often better than a Google search.

### 2. Generating Standard Code

Ask for "generate a paginated REST endpoint with Spring" and it produces something like this, correct on the first try:

```java
@GetMapping
public ResponseEntity<Page<OrderResponse>> getAllOrders(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sortBy) {

    Pageable pageable = PageRequest.of(page, size,
                        Sort.by(sortBy).descending());
    return ResponseEntity.ok(orderService.findAll(pageable));
}
```

For CRUD code, standard configurations, known patterns — it's very fast and often correct.

### 3. Detecting Known Problematic Patterns

```java
@Service
public class OrderService {

    @Autowired
    private NotificationService notificationService; // field injection

    public void createOrder(Order order) {
        // 80 lines of mixed concerns
    }
}
```

AI correctly identifies:
- Field injection → testability problem
- Method too long → SRP violation
- Tight coupling with NotificationService

It recognizes documented anti-patterns well.

### 4. Transformation and Reformulation

- Give it: messy technical text → It produces: clear, structured explanation
- Give it: verbose code → It produces: a more readable version
- Give it: a compilation error → It identifies: often the cause correctly

### 5. Simulating Interview Questions

It can play the role of a technical recruiter and produce relevant questions. Useful for preparation. But with an important limitation covered later.

---

## Part 2 — Where AI Starts Having Limits

### 1. Non-Standard Code

**Situation:** a bug specific to your environment, an unusual version combination, undocumented behavior.

**What AI will do:** propose plausible solutions, often the right one in 2-3 tries, but without truly "understanding" why it doesn't work in your specific case.

**What it cannot do:**
- Read your logs in real time
- Sense what's wrong in your specific environment
- Have the intuition that comes from 10 years of debugging

### 2. Trade-offs with Real Constraints

**Abstract question:** "Kafka or RabbitMQ?" → It answers well. Lists criteria, use cases.

**Real question:** "My team of 3 has never operated Kafka, we have a deadline in 6 weeks, our hosting provider doesn't offer managed Kafka, and our CTO wants to minimize new technologies. Kafka or RabbitMQ?"

It can list relevant points. But it hasn't lived the pressure of that decision. It doesn't know what learning Kafka really costs a team in that context. It doesn't feel the risk.

**The difference:** A real trade-off integrates human, organizational, political, and emotional parameters. AI doesn't have access to that.

### 3. Detecting What Will Break in Production

AI can tell you: "Watch out for N+1 query performance problems."

**What it cannot do:**
- Sense that *this* query, with *that* data volume, with *those* access patterns, will blow up on a Friday night
- Have the "this smells bad" instinct that comes from real incident experience

---

## Part 3 — What AI Really Cannot Do

### 1. Giving You Procedural Memory

This is the core of your current problem.

- AI can explain perfectly how Kafka works.
- AI cannot replace the moment *you* configured a consumer group, got a deserialization error, and spent 2 hours figuring out why messages weren't being consumed.

**The difference in an interview:**

With AI alone:
> "Kafka uses a consumer group system where each partition is assigned to a single consumer..."
> Correct but sounds recited.

With real experience:
> "I had a problem where two instances of my service were consuming the same messages in duplicate. It took me a while to realize I had two different consumer groups instead of one. What that taught me about partitioning..."
> Alive. Creates trust immediately.

**AI can show you the pool. It can't swim for you.**

### 2. Giving You Real Confidence

Technical confidence comes from:

1. Encountering a problem
2. Not knowing what to do
3. Trying, failing, searching
4. Finally understanding
5. Having the solution in your hands

AI skips steps 2, 3, 4. It gives you 5 directly.

The problem: steps 2, 3, 4 are precisely where confidence is built.

When you solve a problem alone:
- Your brain encodes "I handled that"
- Next time you're less anxious facing the unknown
- You develop tolerance for ambiguity

When AI solves for you:
- Your brain encodes "I watched someone handle that"
- Next time the unknown stays unknown
- You stay dependent

### 3. Detecting What You Really Understand

Classic scenario:

You read AI's explanation about JPA transactions. It's clear. You understand while reading. You think: "ok I get it."

Three days later, in an interview:
> "Explain what happens if a `@Transactional` method calls another `@Transactional` method in the same bean."

And then... blank.

**Why?** Because recognizing an explanation ≠ owning the concept.

AI cannot tell the difference between you understanding and you recognizing something plausible. Neither can you, in the moment. That's the trap of passive comprehension.

### 4. Navigating Real Ambiguity

In an interview or on a mission, the real difficulty is:

> "We have this problem, we don't know exactly what causes it, logs are partial, the environment is poorly documented, we need a decision in 30 minutes."

AI in this context:
- Can help structure your thinking
- Can suggest leads

But it cannot:
- Prioritize with your intuition
- Sense what's urgent vs what can wait
- Communicate with the team under stress
- Take responsibility for the decision

### 5. Simulating a Real Experienced Recruiter

AI can:
- Ask relevant interview questions
- Evaluate if your answer contains the right keywords
- Suggest how to improve your response

AI cannot:
- Detect whether you're reciting or truly understanding
- Sense your comfort level with a subject
- Drill down exactly where your understanding stops
- Have the experience of having seen 200 candidates for this role

An experienced technical recruiter does exactly that. They ask a question. Based on your answer, they drill deeper. Not based on the words you use, but on *how* you use them.

Very hard to simulate.

---

## Part 4 — The Specific Danger for Developers

### The Cognitive Dependency Cycle

**Phase 1 — Perceived Productivity**
- You use AI for a problem
- It works. You're fast. You ship. It feels good.

**Phase 2 — Silent Erosion**
- You use AI earlier and earlier in your thinking process
- Cognitive friction disappears
- Memorization weakens

**Phase 3 — The Revealer**
- Technical interview
- Network outage
- Production incident at 3am
- Code review with a senior

And you realize you don't really own the concepts.

This isn't a lack of intelligence. It's a documented effect of cognitive delegation.

### The Right Approach — The Model to Adopt

**BAD USAGE — Too early**
```
Problem encountered
  → Ask AI immediately
    → Apply the solution
      → Move on
```
Result: short-term productivity, long-term fragility.

**GOOD USAGE — Friction first**
```
Problem encountered
  → Think alone (at least 20-30 min)
    Try, fail, search
      → If truly stuck → AI as an unblocking tool,
        not a thinking tool
          → Understand WHY its solution works
            Modify it, adapt it
              → Explain it out loud without AI
```
Result: a bit slower, much more solid.

### The Right Way to Use AI Once the Project is Done

| Phase | Approach |
|-------|----------|
| Project phase (now) | No AI. Maximum friction. |
| Oral prep | AI as simulated recruiter. You speak. It evaluates. You don't read its answers. You produce your own. |
| Real interview | Obviously without AI. |
| On the job | AI as an accelerator, not a replacement brain. You architect. You decide. It helps you go faster on execution. |

---

## Summary in One Sentence

AI is an amplification tool. It amplifies what you already own. If you own little, it creates an illusion of competence. If you own a lot, it makes you formidable. That's why building the foundation without it first isn't an anti-AI stance. It's the smartest way to use it later.
