# Bank Transaction Simulator

A console-based banking application built with core Java — no frameworks, no external libraries.

## Features
- Open new accounts with a unique 8-digit account number
- 4-digit PIN authentication with 3-attempt lockout
- Deposit and withdraw money with input validation
- Check balance, mini statement (last 5 txns), full statement
- Rule-based fraud detection — transactions above Rs. 50,000 are flagged
- CSV-based data persistence — accounts and transactions saved to file, reloaded on restart

## Project Structure
```
BankApp/
├── BankApp.java       — Main class, menu loop, user input
├── Bank.java          — Manages all accounts, coordinates saving/loading
├── Account.java       — Account logic: deposit, withdraw, PIN check, fraud detection
├── Transaction.java   — Single transaction record with CSV serialization
└── DataStore.java     — Reads and writes accounts.csv and transactions.csv
```

## How to Run
```bash
javac *.java
java BankApp
```

## Data Storage
Two CSV files are auto-created in the same folder:
- accounts.csv — one line per account (account number, name, PIN, balance)
- transactions.csv — one line per transaction (account number, type, amount, timestamp, flagged)

Data persists between sessions.

## Concepts Used
- Object-Oriented Programming (Encapsulation, Separation of Concerns)
- File I/O (BufferedReader, BufferedWriter, FileReader, FileWriter)
- Collections (HashMap, ArrayList)
- Enum, static methods, exception handling
- Input validation

## Design Decisions
- No database — CSV files keep it dependency-free while still persisting data
- PIN authentication with 3-attempt lockout mimics real ATM behaviour
- Fraud detection is rule-based: transactions above Rs. 50,000 are flagged
- DataStore is a separate class so all file I/O logic is in one place (Single Responsibility Principle)
