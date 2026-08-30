-- ============================================================
-- QUIZ ARENA — SAMPLE DATA
-- Run after schema.sql:
--   SOURCE sample_data.sql;
-- ============================================================

USE quiz_arena;

INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_answer, explanation, category, difficulty, points) VALUES
-- JAVA
('What is the default value of a boolean variable in Java?', 'true', 'false', 'null', '0', 'B', 'Uninitialized boolean instance/class variables default to false in Java.', 'Java', 'Easy', 100),
('Which keyword is used to inherit a class in Java?', 'implements', 'extends', 'inherits', 'super', 'B', 'The extends keyword is used for class inheritance in Java.', 'Java', 'Easy', 100),
('Which collection class allows duplicate elements and maintains insertion order?', 'HashSet', 'TreeSet', 'ArrayList', 'HashMap', 'C', 'ArrayList is an ordered, index-based collection that permits duplicates.', 'Java', 'Easy', 100),
('What does the JVM stand for?', 'Java Virtual Machine', 'Java Verified Method', 'Java Variable Manager', 'Java Visual Model', 'A', 'The JVM executes Java bytecode and provides platform independence.', 'Java', 'Easy', 100),
('Which of these is NOT a valid access modifier in Java?', 'public', 'private', 'protected', 'internal', 'D', 'Java has public, private, protected, and default — internal is a C# modifier.', 'Java', 'Medium', 150),
('What is the output of 5 / 2 in Java when both operands are int?', '2.5', '2', '3', 'Compile error', 'B', 'Integer division in Java truncates the decimal part, giving 2.', 'Java', 'Medium', 150),
('Which mechanism allows a class to have multiple methods with the same name but different parameters?', 'Overriding', 'Overloading', 'Polymorphism', 'Encapsulation', 'B', 'Method overloading lets a class define multiple methods with the same name and different signatures.', 'Java', 'Medium', 150),
('Which keyword prevents a class from being subclassed?', 'static', 'final', 'const', 'sealed', 'B', 'A class declared final cannot be extended by any other class.', 'Java', 'Hard', 200),
('What is a functional interface in Java?', 'An interface with only static methods', 'An interface with exactly one abstract method', 'An interface with no methods', 'An interface that extends multiple interfaces', 'B', 'Functional interfaces have a single abstract method and are used with lambda expressions.', 'Java', 'Hard', 200),

-- PYTHON
('Which symbol is used for comments in Python?', '//', '#', '--', '/*', 'B', 'Python uses the hash symbol (#) to start a single-line comment.', 'Python', 'Easy', 100),
('What is the correct file extension for Python files?', '.py', '.pt', '.pyt', '.python', 'A', 'Python source files use the .py extension.', 'Python', 'Easy', 100),
('Which data type is immutable in Python?', 'List', 'Dictionary', 'Tuple', 'Set', 'C', 'Tuples cannot be modified after creation, making them immutable.', 'Python', 'Medium', 150),
('What does the "len()" function do in Python?', 'Returns the largest item', 'Returns the length of an object', 'Rounds a number', 'Converts to a list', 'B', 'len() returns the number of items in an object such as a string or list.', 'Python', 'Easy', 100),
('What is a lambda function in Python?', 'A named multi-line function', 'A small anonymous function', 'A class constructor', 'A loop structure', 'B', 'Lambda functions are small, unnamed, single-expression functions defined with the lambda keyword.', 'Python', 'Medium', 150),
('Which module is used for regular expressions in Python?', 're', 'regex', 'pyregex', 'match', 'A', 'The built-in "re" module provides regular expression support in Python.', 'Python', 'Hard', 200),

-- SQL
('Which SQL clause is used to filter rows before grouping?', 'HAVING', 'WHERE', 'GROUP BY', 'ORDER BY', 'B', 'WHERE filters individual rows before any grouping occurs; HAVING filters after grouping.', 'SQL', 'Easy', 100),
('Which SQL keyword is used to remove duplicate rows?', 'UNIQUE', 'DISTINCT', 'FILTER', 'REMOVE', 'B', 'The DISTINCT keyword eliminates duplicate rows from a result set.', 'SQL', 'Easy', 100),
('Which type of JOIN returns only matching rows from both tables?', 'LEFT JOIN', 'RIGHT JOIN', 'INNER JOIN', 'FULL OUTER JOIN', 'C', 'INNER JOIN returns only the rows that have matching values in both joined tables.', 'SQL', 'Medium', 150),
('What does the SQL "GROUP BY" clause do?', 'Sorts rows', 'Groups rows sharing a value into summary rows', 'Removes duplicate columns', 'Joins two tables', 'B', 'GROUP BY groups rows that share the same value into summary rows, often used with aggregates.', 'SQL', 'Medium', 150),
('Which SQL command is used to change existing data in a table?', 'MODIFY', 'UPDATE', 'CHANGE', 'ALTER', 'B', 'The UPDATE statement modifies existing records in a table.', 'SQL', 'Easy', 100),
('What is a primary key constraint used for?', 'Encrypting data', 'Uniquely identifying each row', 'Sorting a table', 'Compressing storage', 'B', 'A primary key uniquely identifies every record in a table and cannot contain NULLs.', 'SQL', 'Hard', 200),

-- HTML
('Which HTML tag is used to create a hyperlink?', '<link>', '<a>', '<href>', '<nav>', 'B', 'The <a> (anchor) tag defines a hyperlink using the href attribute.', 'HTML', 'Easy', 100),
('Which tag is used to define an unordered list?', '<ol>', '<list>', '<ul>', '<li>', 'C', 'The <ul> tag defines an unordered (bulleted) list.', 'HTML', 'Easy', 100),
('What does the "alt" attribute of an <img> tag provide?', 'Image alignment', 'Alternate text for accessibility', 'Image animation', 'Image border', 'B', 'The alt attribute gives descriptive text used by screen readers and shown if the image fails to load.', 'HTML', 'Medium', 150),
('Which HTML5 element is used for playing video?', '<media>', '<movie>', '<video>', '<film>', 'C', 'The <video> element embeds video content directly in HTML5.', 'HTML', 'Easy', 100),

-- CSS
('Which CSS property changes the text color of an element?', 'font-color', 'text-color', 'color', 'foreground', 'C', 'The "color" property sets the color of text content in CSS.', 'CSS', 'Easy', 100),
('Which CSS layout model arranges items in a single row or column with flexible sizing?', 'Grid', 'Flexbox', 'Float', 'Table', 'B', 'Flexbox (flexible box layout) arranges items along a single axis with flexible sizing.', 'CSS', 'Medium', 150),
('Which CSS property is used to create rounded corners?', 'corner-radius', 'border-radius', 'box-radius', 'edge-radius', 'B', 'border-radius rounds the corners of an element''s border box.', 'CSS', 'Easy', 100),
('What does "z-index" control in CSS?', 'Zoom level', 'Stacking order along the z-axis', 'Font size scaling', 'Grid column count', 'B', 'z-index controls which elements appear in front of or behind others when they overlap.', 'CSS', 'Hard', 200),

-- JAVASCRIPT
('Which keyword declares a block-scoped variable in JavaScript?', 'var', 'let', 'global', 'define', 'B', 'let declares a block-scoped variable, unlike var which is function-scoped.', 'JavaScript', 'Easy', 100),
('What does "===" check for in JavaScript?', 'Value equality only', 'Value and type equality', 'Reference equality only', 'Nothing, it is invalid', 'B', 'The strict equality operator "===" compares both value and type without type coercion.', 'JavaScript', 'Medium', 150),
('Which method converts a JSON string into a JavaScript object?', 'JSON.stringify()', 'JSON.parse()', 'JSON.toObject()', 'Object.fromJSON()', 'B', 'JSON.parse() converts a JSON-formatted string into a JavaScript object.', 'JavaScript', 'Medium', 150),
('What is a "Promise" used for in JavaScript?', 'Styling elements', 'Handling asynchronous operations', 'Declaring variables', 'Defining classes', 'B', 'A Promise represents the eventual completion (or failure) of an asynchronous operation.', 'JavaScript', 'Hard', 200),

-- DATA STRUCTURES
('Which data structure uses LIFO (Last In First Out) ordering?', 'Queue', 'Stack', 'Linked List', 'Tree', 'B', 'A stack follows LIFO order — the last element pushed is the first popped.', 'Data Structures', 'Easy', 100),
('What is the time complexity of binary search on a sorted array?', 'O(n)', 'O(n^2)', 'O(log n)', 'O(1)', 'C', 'Binary search halves the search space each step, giving O(log n) complexity.', 'Data Structures', 'Medium', 150),
('Which data structure uses FIFO (First In First Out) ordering?', 'Stack', 'Queue', 'Heap', 'Graph', 'B', 'A queue processes elements in First In First Out order.', 'Data Structures', 'Easy', 100),
('Which traversal visits a binary tree in Left-Root-Right order?', 'Preorder', 'Postorder', 'Inorder', 'Level order', 'C', 'Inorder traversal visits the left subtree, then the root, then the right subtree.', 'Data Structures', 'Hard', 200),

-- ARTIFICIAL INTELLIGENCE
('What does "AI" stand for?', 'Automated Interface', 'Artificial Intelligence', 'Algorithmic Input', 'Applied Informatics', 'B', 'AI stands for Artificial Intelligence — the simulation of human intelligence by machines.', 'Artificial Intelligence', 'Easy', 100),
('Which technique trains models using labeled input-output pairs?', 'Unsupervised learning', 'Supervised learning', 'Reinforcement learning', 'Clustering', 'B', 'Supervised learning trains a model on labeled data pairing inputs with known correct outputs.', 'Artificial Intelligence', 'Medium', 150),
('What is "overfitting" in machine learning?', 'A model that generalizes well', 'A model that performs poorly on training data', 'A model that memorizes training data but fails on new data', 'A model with too few parameters', 'C', 'Overfitting occurs when a model fits training data too closely and fails to generalize to new data.', 'Artificial Intelligence', 'Hard', 200),
('Which neural network architecture is commonly used for image recognition?', 'RNN', 'CNN', 'GAN', 'MLP only', 'B', 'Convolutional Neural Networks (CNNs) are widely used for image recognition tasks.', 'Artificial Intelligence', 'Hard', 200);
