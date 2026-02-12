# Discrete Structures Laboratory Series (CS214)

This repository provides a formal and technical overview of the Discrete Structures (CS214) laboratory series completed at Alexandria University – Faculty of Engineering.

The project series focuses on the intersection of Discrete Mathematics and Software Engineering, implemented entirely using Java. The labs emphasize logical reasoning, algorithmic number theory, and optimized set operations.

## 📌 Project Overview

This repository contains three major laboratory projects:

* Logic Solver & Inference Engine

* Number Theory Toolkit

* Sets & Bit Manipulation Framework

* Each lab demonstrates the practical implementation of core discrete mathematics concepts through efficient algorithms and structured design.

## 👥 Team Members

* Mohamed Abdallah Yassin Mohamed

* Mohamed Ahmed ElSayed ElMansy

## 🛠 Lab 1: Logic Solver & Inference Engine
### 1️⃣ Logical Expression Solver

A robust parser designed to process propositional logic expressions.

🔹 Supported Logical Operators

Negation (~)

Conjunction (^)

Disjunction (V)

Implication (>)

🔹 Architecture

Implements a stack-based algorithm

Converts expressions to Postfix (Reverse Polish Notation)

Ensures correct operator precedence and evaluation

🔹 Variable Management

Uses a HashMap to store user-defined boolean values

Enables flexible variable assignment and evaluation

### 2️⃣ Inference Engine

A modular engine that applies fundamental logical inference rules.

🔹 Implemented Rules

Modus Ponens

Modus Tollens

Hypothetical Syllogism

Disjunctive Syllogism

Resolution

🔹 Key Features

Automatic simplification of double negation

Example: ~~p → p

Handles complex negated consequents

Structured rule-based reasoning system

## 🔢 Lab 2: Number Theory Toolkit

This lab implements foundational number theory algorithms with optimized approaches.

### 1️⃣ Primality & Factorization
🔹 Sieve of Eratosthenes

Efficiently identifies prime numbers up to a specified limit

Uses a Boolean flag array

Time complexity: O(n log log n)

🔹 Prime Factorization

Computes prime factors of a positive integer

Tracks multiplicity (exponents) using a Map

Structured factor representation

### 2️⃣ GCD and LCM Computation

Two distinct methodologies are implemented:

🔹 Euclidean Algorithm

Efficient computation of GCD

Uses product relationship for LCM

Time complexity: O(log n)

🔹 Prime Factorization Method

GCD: Minimum exponent of common primes

LCM: Maximum exponent of involved primes

Demonstrates theoretical understanding of number theory

## 💻 Lab 3: Sets & Bit Manipulation

Implementation of a highly optimized Set data structure using bitwise operations.

### 1️⃣ Basic Bit Operations

Manual implementation of binary manipulation functions:

getBit

setBit

clearBit

updateBit

### 2️⃣ Bitwise Set Theory
🔹 Data Representation

Each set is represented as a bitmask

Defined relative to a universal set (U)

🔹 Supported Operations

Union

Intersection

Complement

Difference

Cardinality

🔹 Performance Optimization

Uses a Map to associate universal elements with bit indices

Enables O(1) index retrieval

High-performance bitwise manipulation

## 🚀 How to Run
✅ Requirements

JDK 8 or higher

🔹 Compilation
javac *.java

🔹 Execution

Run the desired module (e.g., Main or the specific lab entry point):

java Main


Follow the CLI prompts to:

Input logical expressions

Enter numerical values

Define set elements

## 📚 Educational Value

This laboratory series demonstrates the practical application of:

Discrete Mathematics

Logical Reasoning

Number Theory

Bit-Level Optimization

Efficient Algorithm Design

Structured Java Programming
