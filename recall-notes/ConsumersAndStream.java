/*
 * ============================================================
 * QUICK RECALL — FUNCTIONAL INTERFACES & STREAMS
 * ============================================================
 *
 * Functional Interface:
 * An interface containing exactly one abstract method.
 * A lambda expression provides its implementation.
 *
 * ------------------------------------------------------------
 * 1. Predicate<T> — Takes something, returns boolean
 * ------------------------------------------------------------
 *
 * Method: boolean test(T t)
 *
 * filter(path -> Files.isRegularFile(path))
 *
 * Input  : Path
 * Output : true / false
 * Purpose: Decide whether an element should pass.
 *
 * Equivalent:
 *
 * Predicate<Path> predicate = new Predicate<Path>() {
 *     @Override
 *     public boolean test(Path path) {
 *         return Files.isRegularFile(path);
 *     }
 * };
 *
 * ------------------------------------------------------------
 * 2. Consumer<T> — Takes something, returns nothing
 * ------------------------------------------------------------
 *
 * Method: void accept(T t)
 *
 * forEach(path -> System.out.println(path))
 *
 * Input  : Path
 * Output : void
 * Purpose: Perform an action on an element.
 *
 * Equivalent:
 *
 * Consumer<Path> consumer = new Consumer<Path>() {
 *     @Override
 *     public void accept(Path path) {
 *         System.out.println(path);
 *     }
 * };
 *
 * ------------------------------------------------------------
 * 3. Function<T, R> — Takes something, returns something
 * ------------------------------------------------------------
 *
 * Method: R apply(T t)
 *
 * computeIfAbsent(size, k -> new ArrayList<>())
 *
 * Input  : Long (key)
 * Output : List<Path>
 * Purpose: Create a list when the key is missing or maps to null.
 *
 * Equivalent:
 *
 * Function<Long, List<Path>> function =
 *     new Function<Long, List<Path>>() {
 *         @Override
 *         public List<Path> apply(Long k) {
 *             return new ArrayList<>();
 *         }
 *     };
 *
 * ------------------------------------------------------------
 * 4. EXECUTION FLOW
 * ------------------------------------------------------------
 *
 * Files.walk(directory)
 *     -> Lazily traverses files and directories recursively.
 *
 * filter()
 *     -> Calls predicate.test(path)
 *     -> true  = pass
 *     -> false = skip
 *
 * forEach()
 *     -> Calls consumer.accept(path)
 *     -> Reads file size.
 *
 * computeIfAbsent()
 *     -> Existing non-null value? Return existing list.
 *     -> Missing/null value? Call function.apply(size).
 *     -> Store and return the newly created list.
 *
 * .add(path)
 *     -> Adds the current path to the returned list.
 *
 * ------------------------------------------------------------
 * 5. DRY RUN
 * ------------------------------------------------------------
 *
 * a.txt = 100 bytes
 * b.txt = 200 bytes
 * c.txt = 100 bytes
 *
 * a.txt -> Create list -> {100=[a.txt]}
 * b.txt -> Create list -> {100=[a.txt], 200=[b.txt]}
 * c.txt -> Reuse list  -> {100=[a.txt,c.txt], 200=[b.txt]}
 *
 * ------------------------------------------------------------
 * 6. IMPORTANT REMINDERS
 * ------------------------------------------------------------
 *
 * - Lambda provides implementation. Java calls the method.
 * - Variable names (path, k) are chosen by us.
 * - k represents the key passed to computeIfAbsent().
 * - filter() is an intermediate operation (lazy).
 * - forEach() is a terminal operation (starts processing).
 * - try-with-resources automatically closes the stream.
 * - Inner catch handles individual file size failures.
 * - Outer catch handles IOException when opening the walk.
 * - During traversal, I/O failures can throw UncheckedIOException.
 *
 * ============================================================
 * MEMORY TRICK
 * ============================================================
 *
 * Predicate<T>    -> test()   -> T -> boolean  -> CHECK
 * Consumer<T>     -> accept() -> T -> void     -> PERFORM
 * Function<T, R>  -> apply()  -> T -> R        -> TRANSFORM
 * Supplier<T>     -> get()    -> () -> T       -> PROVIDE
 *
 * ============================================================
 */