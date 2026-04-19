import java.util.List;
import java.util.Scanner;

/**
 * MathCoreCLI  –  Command-line interface
 * Same Newton-Raphson logic, usable without a display.
 *
 * Compile & run:
 *   javac NewtonRaphsonCalculator.java MathCoreCLI.java
 *   java MathCoreCLI
 */
public class MathCoreCLI {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════╗");
        System.out.println("║  MathCore – Newton-Raphson Calculator     ║");
        System.out.println("╚═══════════════════════════════════════════╝");
        System.out.println();

        try (Scanner sc = new Scanner(System.in)) {

            while (true) {
                System.out.print("Enter f(x)  [or 'quit' to exit]: ");
                String funcStr = sc.nextLine().trim();
                if (funcStr.equalsIgnoreCase("quit")) break;
                if (funcStr.isEmpty()) continue;

                System.out.print("Initial guess x₀: ");
                double x0;
                try {
                    x0 = Double.parseDouble(sc.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("  ✗ Invalid number. Try again.\n");
                    continue;
                }

                System.out.print("Max iterations (1-50) [default 10]: ");
                String iterStr = sc.nextLine().trim();
                int maxIter = iterStr.isEmpty() ? 10 : Integer.parseInt(iterStr);

                System.out.println();
                try {
                    NewtonRaphsonCalculator.Result result =
                            NewtonRaphsonCalculator.compute(funcStr, x0, maxIter);
                    printResults(result, funcStr);
                } catch (Exception ex) {
                    System.out.println("  ✗ Error: " + ex.getMessage() + "\n");
                }
            }
        }

        System.out.println("Goodbye!");
    }

    private static void printResults(NewtonRaphsonCalculator.Result result, String funcStr) {
        List<NewtonRaphsonCalculator.Iteration> iters = result.iterations;
        NewtonRaphsonCalculator.Iteration last = iters.get(iters.size() - 1);

        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.printf( "│  Final Root         : %-30.8f │%n", result.finalRoot);
        System.out.printf( "│  Total Iterations   : %-30d │%n", result.totalIterations);
        System.out.printf( "│  Final Error        : %-30.4e │%n", last.error);
        double fx = NewtonRaphsonCalculator.evaluate(funcStr, result.finalRoot);
        System.out.printf( "│  f(root)            : %-30.4e │%n", fx);
        System.out.println("└─────────────────────────────────────────────────────┘");
        System.out.println();

        // Iteration table
        System.out.printf("%-4s  %-14s  %-14s  %-14s  %-14s  %-12s%n",
                "n", "xₙ", "f(xₙ)", "f'(xₙ)", "xₙ₊₁", "Error");
        System.out.println("─".repeat(80));
        for (NewtonRaphsonCalculator.Iteration it : iters) {
            System.out.printf("%-4d  %-14.8f  %-14.8f  %-14.8f  %-14.8f  %-12.4e%n",
                    it.n, it.xn, it.fx, it.fpx, it.xn1, it.error);
        }
        System.out.println();
    }
}
