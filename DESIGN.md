# Design Document - Theme Park Attraction and Visitor Management System (Skeleton)

This document explains the class model of Assignment 2 and, more importantly, *why* it was
built this way. The assessment rewards a design you can justify, so every section states the
decision first and the reasoning afterwards. The demonstration is driven from
`AssignmentTwo.main`; the requirements are those of the PROG2004 Assessment 2 brief.

---

## 1. What the system is

A single-day model of a theme park: staff operate attractions (rides and shows), visitors wait
in lines and are served in cycles, each attraction remembers whom it served, the whole park is
managed as one collection, its state can be saved and restored, and several attractions can
operate at the same time.

It is deliberately a **skeleton**, not an application. There is no interface, no menu and no
real user; the console output is the only window into the system, so every state-changing
method logs what it did. `AssignmentTwo` is only the scripted simulation that drives the model.

---

## 2. Class model at a glance

```text
                        ParkPerson (abstract, immutable)
                        + id : String (digits only)
                        + name : String
                        + age : int
                        + getPersonType()            abstract
                        + getRoleSpecificDetails()   abstract
                        + final toString(), final equals()/hashCode() by class + id
                              |
              +---------------+----------------+
              |                                |
          Staff (final)                     Visitor (final, Comparable<Visitor>)
          + jobTitle                        + ticketType
          + yearsOfService                  + compareTo(): age, then id
          + inspectionsCarriedOut : List<InspectionResult>
          + performInspection(Inspectable)
          + beginInspection / completeInspection

  Inspectable (interface)  <..  Ride        (Ride extends Attraction)
                           <..  Toilet      (no common ancestor with Attraction)
                           + getInspectionId()/getInspectionLabel()
                           + isClosedForInspection()
                           + beginInspection(String)
                           + completeInspection(InspectionResult)
                           + getLastInspectionResult()/reportStatus()

                        Attraction (abstract)
                        + id, name : String
                        + waitingLine   : Queue<Visitor>    (LinkedList)
                        + serviceHistory: List<Visitor>     (ArrayList)
                        + operator      : Staff  (0..1)
                        + visitorsPerCycle, cyclesCompleted : int
                        + runCycle() final  (template method)
                        + refusalReason()   abstract
                              |
                     +--------+--------+
                     |                 |
                Ride (final,       Show (final,
                implements          not Inspectable)
                Inspectable)

  Park (final) --1..*--> Attraction                       Map<String, Attraction>
                                                        (LinkedHashMap)
     + totalVisitorsServed : int, updated in synchronized methods

  ParkStorage (final, static) --> RestoreReport (final, immutable)
  AttractionRunTask (final, implements Runnable) --> Park, Attraction
  AssignmentTwo (final) : main() split into the eight required parts
```

`ParkValidation` is a small utility class holding the validation rules that unrelated classes
share (numeric identifier, mandatory text, numeric range), so a rule is written once.
`ParkText` renders the shared console layout for every printable class, and `InspectionState`
holds the inspection lifecycle that `Ride` and `Toilet` compose rather than duplicate.

---

## 3. Key design decisions, part by part

### Part 1 - People

**Decision: one abstract `ParkPerson` base class, two final concrete types.**

* Staff and visitors share three attributes (id, name, age), the identity rule and the printed
  layout. Writing that once in a base class removes duplication and gives the two types a
  genuine "is-a" relationship: both *are* people in the park.
* The base class is `abstract` because a person who is neither staff nor a visitor has no role
  in the park. `new ParkPerson(...)` must not compile, and it does not. The demonstration keeps
  a commented-out attempt to make this visible.
* Each concrete type adds one role-specific attribute: `Staff` a job title and years of
  service, `Visitor` a ticket type. This satisfies "at least some additional information
  appropriate to its role".

**Decision: immutable objects - private final fields, validation in the constructor, getters
only, no setters.**

* "External code may read but never put an object into an invalid state" is enforced by
  construction rather than by convention: every value is validated before it is stored
  (`ParkValidation.requireNumericId`, `requireText`, `requireRange`), all fields are
  `private final`, and there is no setter to bypass the rules. A staff member additionally
  tightens the base-age rule through `requireMinimumAge`, which runs before construction
  finishes, so an under-age staff object can never exist.
* Collections exposed to callers are returned as unmodifiable views
  (`Staff.getInspectionsCarriedOut`, `Attraction.getWaitingVisitors`,
  `Attraction.getServiceHistory`), so a caller cannot corrupt internal state through a getter.

**Decision: `equals`/`hashCode` are `final` in the base class and compare the concrete class
plus the identifier.**

* The park must answer "is this the same visitor?" after the same person is seen again (in a
  second queue, in another attraction's history, in a restored backup). Identity is the ID,
  because that is the stable, real-world identity a park would use.
* The methods are `final` so a subclass cannot weaken the rule, and the concrete-class check
  prevents a staff member and a visitor who happen to share ID `1001` from being treated as
  the same person.
* This is the mechanism Part 6 relies on when a `HashSet` de-duplicates visitors, and Part 4
  relies on when a history answers "have I served this person?".

**Decision: `Visitor implements Comparable<Visitor>`, ordering by age (then id).**

* "Visitors can be ordered by age" is implemented *in the visitor class*, so
  `Collections.sort(visitors)` works with no comparator. The id fallback keeps the comparison
  consistent (it never reports two different visitors as equal) and makes the order repeatable
  when two guests share an age.

**Decision: several constructors.** `Visitor(id, name, age)` and `Staff(id, name, age)` supply
sensible defaults (Day Pass, Park Attendant / 0 years), while the full constructors expose every
attribute. Callers that do not care about an attribute do not have to repeat it.

### Part 2 - Attractions, facilities and the inspection contract

**Decision: abstract `Attraction` owns everything rides and shows share; `Ride` and `Show`
are final subclasses.**

Shared state and behaviour are written once in `Attraction`: identifier, name, waiting queue,
service history, operator, batch size, cycle counter, and the whole queue/history/cycle
machinery. Nothing is duplicated in `Ride` or `Show`; the subclasses only add their specific
data (ride height/duration, show stage/duration) and their specific cycle rule.

**Decision: the cycle is a template method.**

`Attraction.runCycle()` is `final` and contains the algorithm every attraction follows: ask
`refusalReason()`, take up to `visitorsPerCycle` visitors from the front of the queue, record
them in the history, increment the cycle counter, log what happened. Only `refusalReason()` is
abstract, and it is the one thing that really differs: a `Ride` refuses without an operator,
while closed for inspection, or with an empty line; a `Show` only needs an operator and
performs even to an empty house. This is the cleanest way to satisfy "shared machinery in one
place, each kind supplies its own rule for running a cycle" without copy-pasting a cycle loop.
The empty-house rule also falls out naturally: a cycle that serves nobody still increments the
counter because the refusal decision is the subclass's, not the template's.

**Decision: the operator is a `Staff` reference held by the attraction (composition), with
`assignOperator`/`removeOperator`.**

An attraction cannot serve a cycle without an operator, and the refusal is checked in
`Ride.refusalReason()`/`Show.refusalReason()` before any serving happens. A staff member is a
real object, so it can be referenced by several attractions (one operator can run more than one
attraction in a day). The link is one-way (attraction -> staff) because the assignment only
needs "who operates me"; a staff-side roster was not required and would duplicate the data.

**Decision: inspections use an interface, `Inspectable`, not an abstract class.**

This is forced by the domain and is the intended lesson of Part 2. A `Ride` already extends
`Attraction`, and Java allows only one superclass, so "inspectable" cannot be inherited from a
second class hierarchy. A `Toilet` is not an attraction at all and shares no ancestor with
`Ride`, yet both must be inspectable; future car parks and first-aid stations must be too.
An interface is exactly the reusable contract for otherwise unrelated types, and it makes
`staff.performInspection(Inspectable)` work for a ride and a toilet with one implementation.

The contract contains only what *any* inspectable thing can do: report its identity and label,
report its status, close while inspection is in progress, record the result, reopen. Waiting
lines, service histories, operators and cycles are attraction-specific and deliberately stay
out - a toilet could not honour them. Conversely `Show` does not implement `Inspectable`,
because a performance is only performers on a stage (and `staff.performInspection(show)` is
kept as a commented-out compile error in the demonstration).

**Decision: `InspectionResult` is a small immutable value object.** The inspected object keeps
its latest result (`getLastInspectionResult`), and the staff member keeps every record it
produced (`getInspectionsCarriedOut`). Both sides of an inspection can therefore report it, and
a record cannot be edited after the fact. The closed flag, the latest result and the logging of
the two transitions live in a small composed helper, `InspectionState`: a ride already extends
`Attraction` and a toilet is unrelated to it, so the two cannot share a superclass and
composition is what keeps their inspection lifecycle identical.

### Part 3 - The waiting line

**Decision: `Queue<Visitor>` backed by `LinkedList`.**

* FIFO is the requirement, and `Queue` is the collection that models "first in, first out"
  directly: `offer` adds at the tail, `poll` removes from the head.
* `LinkedList` implements the `Queue` interface with constant-time add-at-tail and
  remove-at-head and grows without a limit, so "no maximum number of visitors" is free.
* The alternatives are worse fits: `ArrayList` would remove from index 0 in O(n) each time and
  does not express queue semantics; `Stack` is LIFO (wrong order); `HashSet` has no order at
  all; `PriorityQueue` orders by priority, not arrival, so it would break FIFO.
* Every operation logs, including failures: a failed `poll` on an empty line returns `null` and
  reports "the waiting line is empty" instead of throwing.

### Part 4 - The service history

**Decision: `List<Visitor>` backed by `ArrayList`.**

* The history is an ordered, append-only list that must grow without a fixed limit and must be
  able to contain the same visitor more than once (the same guest rides three times, so the
  attraction served three seats). `ArrayList` gives exactly that with cheap append and
  index-based copying for sorting.
* A `Set` would be wrong here precisely because it would collapse repeat visits; the park's
  *distinct visitor* count (Part 6) is where a `Set` belongs.
* Traversal uses the enhanced `for` loop, which is the idiomatic way to walk a collection.

**Decision: two different orderings, with two different mechanisms.**

* By age: `Collections.sort(copy)` uses the natural ordering from Part 1
  (`Visitor.compareTo`), so the age order written for Part 1 is reused, not duplicated.
* By name and ticket type: `Collections.sort(copy, comparator)` where the comparator is an
  **anonymous inner class**. The second ordering must be independent of age, so it cannot be
  the natural ordering; a `Comparator` is the standard mechanism for "a different order on the
  same objects". The comparator uses the name as the primary key and the ticket type as the
  tie-breaker (the additional attribute that decides between two visitors with the same name),
  with the id as a final tie-breaker for a total, repeatable order. A lambda would be shorter
  but is outside the concepts covered by the unit, so an anonymous inner class is used.
* Sorting a copy, never the history itself, keeps the history in service order for its other
  reports.

### Part 5 - Operating an attraction

**Decision: the batch size and cycle counter live in `Attraction`.**

Both are properties of every attraction ("how many visitors per cycle" and "how many cycles
today"), so they belong to the shared base class, are set through its constructor and are
reported by its `toString()`. Different instances simply have different values (a ride with 2
seats per dispatch, a show with 5 admissions per performance).

**Decision: a cycle moves visitors from queue to history through the methods that already
exist in Parts 3 and 4.** `runCycle()` calls `removeNextVisitor()` and
`recordVisitorInHistory()`, so the FIFO and history behaviour is identical whether a visitor is
served by a cycle or manipulated directly in the Part 3/4 demonstrations.

**Decision: refusal is reported, not thrown.** A refused cycle returns `0` and prints the
reason ("no operator is assigned", "the ride is closed while an inspection is underway", "no
visitors are waiting in the line"). The caller can therefore carry on, exactly as Parts 3 and 7
require for failures.

### Part 6 - Managing the park

**Decision: `Map<String, Attraction>` backed by `LinkedHashMap`.**

* The identifier is the key, so `findAttractionById` is one hash lookup instead of a loop -
  which is the explicit requirement.
* `LinkedHashMap` keeps the registration order, so every report is printed in a stable,
  readable order instead of hash order. `HashMap` would be equally fast but would make the
  console output non-deterministic; `TreeMap` would sort by key but costs O(log n) per lookup
  and the order is not needed.

**Decision: seats are counted from the histories, distinct visitors from a `HashSet`.**

* Seats: `getServedSeatCount()` is the size of the service history, so a visitor served three
  times counts three seats.
* Distinct visitors: all history entries of all attractions are added to a `HashSet<Visitor>`.
  Because `Visitor.equals`/`hashCode` identify a person by ID, a visitor who attended several
  attractions is stored once. A `List` would count duplicates; a `Set` is exactly the
  uniqueness tool for this question.
* The difference is the lesson of the part: an ordered list for "every seat" and a unique set
  for "every person".

### Part 7 - Backing up and restoring

**Decision: one plain-text file, one record per line, comma-separated.**

* A park's state is one coherent thing restored in one go, so one file gives one stream to open,
  one stream to close, and one place to report a failure. One file per attraction would need a
  directory listing to discover the files (not covered by the unit's I/O), would multiply the
  streams that must be closed, and could leave a half-restored park when one file is missing.
* Records are grouped by type in a fixed order: `ATTRACTION` lines first, then `OPERATOR`,
  then `QUEUE`, then `HISTORY`. A reader can only attach an operator, a waiting visitor or a
  history visit to an attraction it has already rebuilt, so the write order is chosen to make a
  single sequential read possible.
* `#` lines are comments and are skipped, so the file documents its own format.
* Line format (documented in `ParkStorage`):
  `ATTRACTION,RIDE|SHOW,id,name,visitorsPerCycle,cycles,extra1,extra2` (ride: minimum height,
  duration; show: stage name, duration), `OPERATOR,attractionId,staffId,staffName,age,jobTitle,
  yearsOfService` (only when an operator is assigned), and `QUEUE`/`HISTORY,attractionId,
  visitorId,name,age,ticketType`.
* Known limitation, deliberately documented: a comma or a line break inside a name or label is
  not supported. The save side refuses such a park up front (it reports why and returns
  `false`) rather than writing a "successful" backup that could not be read back. If such a
  line somehow exists in a file, it is reported and skipped, and the rest of the data loads.

**Decision: failures are reported, never fatal; resources are always closed.**

* Missing file: caught as `FileNotFoundException` first and reported; the caller gets a failed
  `RestoreReport`; the program continues with an empty park.
* Unreadable file: caught as `IOException`, reported, and the counts restored so far are kept
  in the report.
* Malformed line: each line is parsed inside its own `try`/`catch`; a bad line is reported with
  its file line number, counted, and skipped, and reading continues with the next line. This is
  why a file with five broken lines still restores all valid attractions.
* Readers and writers are closed in `finally` blocks on every path, and a close failure is
  logged rather than thrown (the data has already been saved or restored by then).
* `RestoreReport` carries the outcome and the counts, so the caller can print one clear
  summary and compare a successful restore with a failed one.
* After the comparison, the demonstration runs one more cycle at a restored ride. That proves
  the restored queue, operator and history form a working park, not just data that happens to
  be equal to the original.

### Part 8 - Running the park concurrently

**Decision: one `Runnable` (`AttractionRunTask`) per attraction, one `Thread` per task, and
`join()` to wait.**

`Thread` + `Runnable` is the mechanism covered by the unit. `main` starts the threads, calls
`join()` on each, and only then reports the final total, so the final number is read after all
work has finished. Each task logs its thread name, which makes the interleaved console output
attributable to the attraction that produced it. A short `Thread.sleep` between cycles makes
the threads genuinely overlap instead of finishing suspiciously fast one after another.

**Decision: the park-wide total lives in `Park` behind `synchronized` methods.**

A plain `total += served` is read-modify-write: two threads can read the same old value and
lose one addition. `Park.recordServedVisitors` and `Park.getTotalVisitorsServed` are both
`synchronized`, so every update and every read is mutually exclusive and no increment can be
lost. The demonstration compares the shared total with the sum of the attractions' own seat
counts and prints `MATCH` (18 = 18 in the current run).

`java.util.concurrent` alternatives (`ExecutorService`, `AtomicInteger`) are deliberately not
used: they are outside the concepts covered by the unit. The same correctness is achieved with
`Thread`/`join`/`synchronized`. The trade-off is a little more boilerplate for the same result.

---

## 4. The four pillars, mapped to the code

### Encapsulation

* `ParkPerson`, `Staff`, `Visitor`, `Attraction`, `Ride`, `Show`, `Toilet`,
  `InspectionResult`, `RestoreReport`: every field is `private` and (except state that is
  changed through a logging method) `final`. There are no setters; all validation happens in
  constructors or in the one method that legitimately changes something.
* `Attraction.getWaitingVisitors()`, `Attraction.getServiceHistory()` and
  `Staff.getInspectionsCarriedOut()` return unmodifiable views, so reading is possible but
  tampering is not.
* Mutation is only available through intention-revealing methods that validate and log:
  `assignOperator`, `removeOperator`, `addVisitorToWaitingLine`, `removeNextVisitor`,
  `recordVisitorInHistory`, `restoreCyclesCompleted`, `beginInspection`, `completeInspection`,
  `recordServedVisitors`.

### Inheritance

* `ParkPerson` -> `Staff`, `Visitor`: shared id/name/age, shared validation, shared
  `toString` template, shared identity rule.
* `Attraction` -> `Ride`, `Show`: shared queue, history, operator, batch size, cycle counter
  and cycle algorithm.
* `ParkValidation` is reused by unrelated classes (composition of utility behaviour rather than
  inheritance).

### Polymorphism

* `Attraction.runCycle()` is one algorithm whose behaviour changes per subclass because
  `refusalReason()` is dispatched to the concrete type: a ride refuses an empty line, a show
  performs to it.
* `Staff.performInspection(Inspectable)` accepts an interface, so the same call inspects a
  `Ride` and a `Toilet` (shown as a loop over `Inspectable[]`).
* `ParkPerson.toString()` is final and calls the abstract `getPersonType()` /
  `getRoleSpecificDetails()`, so printing a `List<ParkPerson>` shows the right details for
  each concrete type without any `instanceof` checks.
* `Attraction` references are used everywhere a concrete attraction is not needed (the park
  map, the seats report and the Part 7 verification loop), so new attraction types plug in
  without changing callers.

### Abstraction

* `ParkPerson` and `Attraction` are abstract and cannot be instantiated: there is no "generic
  person" and no "generic attraction" in the park. This is a design guarantee, not a
  convention.
* `Inspectable` is an interface that exposes only the inspection contract, hiding whether the
  implementation is a ride or a toilet.
* Public APIs are intentionally small: callers see getters, a few intention-revealing
  mutators and the reports; implementation details (the queue implementation, the sorting
  copies, the file format) stay private.

---

## 5. Collections used and why (for the video)

| Where | Type | Why this one | Why not the alternative |
|---|---|---|---|
| Waiting line (Part 3) | `Queue<Visitor>` + `LinkedList` | FIFO: add at tail, remove from head, unbounded | `ArrayList.remove(0)` is O(n) and does not express FIFO; `Stack` is LIFO; `PriorityQueue` orders by priority, not arrival |
| Service history (Part 4) | `List<Visitor>` + `ArrayList` | ordered, grows, duplicates allowed (repeat visits) | `Set` would collapse repeat visits, which are meaningful here |
| Sorting the history | `Collections.sort` with `Comparable` / `Comparator` | natural order by age; anonymous comparator for name + ticket | No sort code is duplicated; a lambda is outside the unit's scope |
| Park attraction index (Part 6) | `Map<String, Attraction>` + `LinkedHashMap` | one-step lookup by id; key order makes reports deterministic | `ArrayList` needs a loop; `TreeMap` is O(log n) and sorted, which is not needed |
| Distinct visitors (Part 6) | `Set<Visitor>` + `HashSet` | uniqueness through `Visitor.equals`/`hashCode` by id | `List` counts a visitor once per visit |
| Staff inspection records (Part 2) | `List<InspectionResult>` + `ArrayList` | ordered growing log of what the staff member did | a fixed array would cap the log |
| Attraction storage helper (Part 7) | `Map<String, Attraction>` + `LinkedHashMap` | attach records to attractions by id while loading | a nested loop would be O(n^2) and less clear |

The three collection "shapes" the brief asks about are therefore all present and all justified:
ordered lists keep everything that happened, a queue keeps arrival order, a map gives keyed
lookup, and a set enforces uniqueness.

---

## 6. Cycle semantics in one place

| Situation | `Ride` | `Show` |
|---|---|---|
| No operator | refuse: no operator | refuse: no operator |
| Closed for inspection | refuse: closed for inspection | n/a - a show is never inspected |
| Waiting line empty | refuse: nobody waiting | run anyway: empty house counts as a cycle |
| Runnable | take up to `visitorsPerCycle` from the front, record them, `cyclesCompleted++` | same, possibly taking nobody |

The rule table is exactly the pair of `refusalReason()` implementations, and the rest of the
cycle is one shared method. That is why the design "answers" the Part 5 design-consideration
questions in code rather than in prose.

---

## 7. File format in one place

```text
# PROG2004 Assessment 2 - theme park backup (Part 7).
# ... format documentation ...
ATTRACTION,RIDE,101,Rainbow Chaser,4,12,120,90
ATTRACTION,SHOW,201,Starlight Parade,30,3,Main Stage,25
OPERATOR,101,9001,David Okafor,31,Ride Operator,6
QUEUE,101,2003,Priya Nair,19,Family Pass
HISTORY,101,2001,Alice Chen,27,Day Pass
```

* Grouped by record type; the order is part of the format because a sequential reader must see
  an attraction before the records that refer to it.
* Fields are trimmed on read; `String.split(",", -1)` keeps trailing empty fields so a missing
  value is detected as a field-count problem.
* A malformed record is reported with its line number, counted in `RestoreReport` and skipped;
  reading continues.
* Names/labels must not contain commas or line breaks (documented limitation; the save step
  refuses such a park before writing, and the park's own data contains none).

---

## 8. What is deliberately not used

The unit assesses the concepts it taught, so the solution stays inside them. Deliberately
excluded: lambda expressions, method references, the Stream API, `record`, `var`, `Optional`,
`try`-with-resources, `enum`, `java.time` (a single day is enough, so a plain int/String model
suffices), `java.nio.file`, serialization, reflection, `ExecutorService`, `AtomicInteger`,
third-party libraries, tests frameworks, GUI toolkits and JDBC.

Where an excluded feature would have been convenient, the covered equivalent is used instead:
anonymous `Comparator` instead of a lambda, `Thread` + `join` instead of an executor,
explicit `finally` close instead of try-with-resources, `static final` constants and ints
instead of enums, `Character.isDigit` instead of a regular expression, plain string
concatenation instead of `StringBuilder`.

`instanceof` is used in a few places where the file format or the verification genuinely needs
the concrete kind (`ParkStorage` when writing a ride or a show, and the Part 7 verification
when comparing type-specific values). It is never used to emulate polymorphism in the cycle,
printing or inspection logic.

---

## 9. Known trade-offs and possible extensions

* **Single-file backup** means a comma or a line break inside a name is unsupported. Accepted
  and documented; the save step refuses such a park instead of writing an unreadable file. An
  escaping rule or a different delimiter would remove the limitation at the cost of a more
  complex format.
* **One operator per attraction.** Real parks roster shifts; the assignment only needs an
  assignable operator, so one `Staff` reference is enough. A roster would be a
  `List<Staff>` plus availability logic.
* **An attraction is not internally synchronized.** Part 8 gives each attraction to exactly one
  thread, so sharing is safe; only the park-wide counter is shared, and that is synchronized.
  Making the attraction itself thread-safe would add locking for no current benefit.
* **Ride height is stored but not enforced.** A `Ride` records its minimum height (and the
  backup preserves it), but `Visitor` does not store a height, so no check is possible yet.
  Adding `heightCm` to `Visitor` and a check in `Ride.runCycle` would be the natural next
  step; parking and first-aid stations would be added simply by implementing `Inspectable`.
* **The demo is long on purpose.** The console is the only window into the system, so the
  scripted simulation exercises successful and failing paths of every part: invalid person
  data, duplicate attraction ids, an empty waiting line, a ride refused when empty, closed, or
  unoperated, a show refused when unoperated, an empty-house performance, a missing backup and
  a corrupted backup.

---

## 10. Where each requirement is demonstrated

| Part | Classes involved | Demonstration method in `AssignmentTwo` |
|---|---|---|
| 1 People | `ParkPerson`, `Staff`, `Visitor` | `partOneModellingThePeople` |
| 2 Attractions and capabilities | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `InspectionResult`, `Staff` | `partTwoModellingTheAttractions` |
| 3 Waiting line | `Attraction` (queue) | `partThreeTheWaitingLine` |
| 4 Service history | `Attraction` (history + sorting) | `partFourTheServiceHistory` |
| 5 Operating an attraction | `Attraction.runCycle`, `Ride`, `Show` | `partFiveOperatingAnAttraction` |
| 6 Managing the park | `Park` | `partSixManagingThePark` |
| 7 Backup and restore | `ParkStorage`, `RestoreReport` | `partSevenBackupAndRestore` |
| 8 Concurrent operation | `Park`, `AttractionRunTask`, `Thread` | `partEightConcurrentOperation` |

The Javadoc on each class explains the same decisions at the point where they are implemented;
this document is the longer argument, and is the basis for the narration video.
