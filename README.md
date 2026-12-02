# Blockchain Based Degree Verification System

**Student:** Muhammad Irshad
**Registration No:** 24P-0542
**Section:** BCS-9A
**Course:** Software Design & Analysis (Assignment 5: SOLID refactoring and Swing GUI)

A Java desktop program (Swing GUI) for issuing and verifying university degrees.
A registrar adds and issues degrees (the hash is stored through a blockchain gateway),
an employer verifies them, and a student can view their own degree and verification link.
It continues Assignments 1 to 4 and uses only core Java (no external libraries).

## Packages and Classes
| Package | Classes |
|---|---|
| `interfaces` | `Displayable` |
| `model` | `User` (abstract), `Registrar`, `Student`, `Employer`, `Degree`, `QRCode`, `VerificationResult`, `BlockchainTransaction`, `BlockchainGateway` (abstract), `SimulatedGateway`, `EthereumGateway` |
| `service` | `DegreeStore`, `DegreeRepository`, `HashCalculator`, `SimpleHashCalculator`, `IssuanceController`, `VerificationController`, `VerificationRule`, `NotFoundRule`, `RevokedRule`, `ValidRule`, `InvalidRule`, `NotIssuedRule`, `DegreeQueryService`, `InputValidator`, `AuthService`, `SampleData` |
| `ui` | `AppFrame`, `ScreenPanel` (abstract), `LoginPanel`, `AddDegreePanel`, `IssuePanel`, `AllRecordsPanel`, `VerifyPanel`, `MyDegreePanel`, `DegreeTableModel` |
| `main` | `Main` (starts the GUI), `OcpDemo` (console proof of OCP) |

## How to Run the GUI
1. Open Eclipse and create a Java Project (untick "Create module-info.java").
2. Copy the `src` folder of this repository into the project and refresh it.
3. Run `src/main/Main.java` as a Java Application. The window opens.
4. Log in with a demo account:
   - Registrar: `registrar1` / `pass123` (Add Degree, Issue / Revoke, All Records)
   - Employer: `employer1` / `emp123` (Verify Degree)
   - Student: `irshad` / `stu123` (My Degree)
5. Try: log in as registrar, issue `D-1001`, log out, log in as employer, verify `D-1001`.
6. Optional OCP proof: run `src/main/OcpDemo.java` and read the console.

Sample data: five degrees `D-1001` to `D-1005`. `D-1005` is already issued at start-up.

## SOLID Summary
- **SRP:** hash calculation moved from `Degree` to `SimpleHashCalculator`; `Degree` returns text instead of printing; input checks are in `InputValidator`; search and counting are in `DegreeQueryService`. GUI classes only collect input and show results.
- **OCP:** the if / else-if chain in `VerificationController` was replaced by `VerificationRule` classes. `NotIssuedRule` was added as a new class without editing any existing class (see `OcpDemo`).
- **DIP:** `IssuanceController` and `VerificationController` depend on `DegreeStore`, `HashCalculator` and `BlockchainGateway` and receive them through the constructor. Only `Main` creates the concrete objects.
- **LSP and ISP:** not applied. Every child already replaces its parent safely, and the interfaces are already small (reasons are in the report).

## GUI Screenshots
![Login screen](docs/login.png)
![Issue / Revoke screen](docs/issue.png)
![Verify Degree screen](docs/verify.png)
