import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;


import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class FeatureEnvySmell {


    public static final String Restore = "\u001B[0m";

    public static final String ANSI_RED = "\u001B[31m";
static long ParameterUsage=0;
static  long totalUsage=0;
static int FEMethods=0;

  //prepares everything needed to calculate feature envy
    public FeatureEnvySmell(String filePath, CompilationUnit cu, String fileDirectory) throws FileNotFoundException {

        File codeFile=new File(filePath);


//try {
    // Setup symbol solver with source root and reflection
    CombinedTypeSolver typeSolver = new CombinedTypeSolver();
    typeSolver.add(new ReflectionTypeSolver());
    typeSolver.add(new JavaParserTypeSolver(filePath)); //"C:\\code\\Ats\\src\\main\\java"));

    JavaSymbolSolver symbolSolver = new JavaSymbolSolver(typeSolver);
    StaticJavaParser.getConfiguration().setSymbolResolver(symbolSolver);
//}
//catch(Exception e)
  //      {
    //        System.out.println("Failed to resolve in FeatureEnvySmell ");
      //  }
        fillObjectCreatedArray(cu);


    }

    private boolean isCallOnVariable(MethodCallExpr mc, String variableName) {

        Optional<Expression> scopeOpt = mc.getScope();

        while (scopeOpt.isPresent()) {
            Expression scope = scopeOpt.get();

            if (scope.isNameExpr()) {
                return scope.asNameExpr()
                        .getNameAsString()
                        .equals(variableName);
            }

            if (scope.isMethodCallExpr()) {
                scopeOpt = scope.asMethodCallExpr().getScope();
            } else if (scope.isFieldAccessExpr()) {
                scopeOpt = Optional.of(
                        scope.asFieldAccessExpr().getScope()
                );
            } else {
                break;
            }
        }

        return false;
    }
    public long objectUsageInMethod(MethodDeclaration method, String variableName)
    {
// Count method calls on the foreign object
        long methodCalls =
                method.findAll(MethodCallExpr.class).stream()
                        .filter(mc ->
                                isCallOnVariable(mc, variableName))
                        .count();

// Count field accesses on the foreign object
        long fieldAccesses =
                method.findAll(FieldAccessExpr.class).stream()
                        .filter(field -> {
                            Expression scope = field.getScope();

                            return scope.isNameExpr()
                                    && scope.asNameExpr()
                                    .getNameAsString()
                                    .equals(variableName);
                        })
                        .count();

        return methodCalls + fieldAccesses;
    }
    public long objectUseage (CompilationUnit cu, String vairableName)
    {
            long calls=0;
            try {
                long methodCalls = cu.findAll(MethodCallExpr.class).stream()
                        .map(MethodCallExpr::getScope)
                        .filter(scope -> scope.isPresent() && scope.get().isNameExpr())
                        .filter(scope -> scope.get().asNameExpr().getNameAsString().equals(vairableName))
                        .count();


                calls=methodCalls;



            }
            catch (Exception e) {
                System.out.println("Error objectUseage '" +  e.getMessage());
            }

        return calls;

    }


    long totalVairableAndUsageInAMethod(CompilationUnit cu, MethodDeclaration method)
    {
       return method.findAll(NameExpr.class).size();

//       AtomicLong total = new AtomicLong();
//        try {
//
//
//            AtomicLong totalVaiarableUsauge = new AtomicLong();
//
//            method.findAll(VariableDeclarator.class).forEach(expr -> {
//                if (expr.getInitializer().isPresent() && expr.getInitializer().get().isObjectCreationExpr()) {
//
//                    ObjectCreationExpr creationExpr = expr.getInitializer().get().asObjectCreationExpr();
//                    long i = objectUsageInMethod(method, expr.getNameAsString());
//                    //System.out.println(Restore + "\n Total usages of vairable '" + expr.getNameAsString() + "' belonging to method " + method.getNameAsString() + " is: " + i);
//
//                    totalVaiarableUsauge.addAndGet(i);
//                    total.set(totalVaiarableUsauge.get());
//                }
//            });
//
//        }
//
//        catch (Exception e)
//            {
//            System.out.println("Error in totalVairableAndUsageInAMethod '" +  e.getMessage());
//        }
//
//
//        return total.get();




    }


    long totalVairableAndUsageGlobal(CompilationUnit cu, MethodDeclaration method)
    {
        AtomicLong total = new AtomicLong();
        try {


            AtomicLong totalVaiarableUsauge = new AtomicLong();

            method.findAll(VariableDeclarator.class).forEach(expr -> {
                if (expr.getInitializer().isPresent() && expr.getInitializer().get().isObjectCreationExpr()) {

                    ObjectCreationExpr creationExpr = expr.getInitializer().get().asObjectCreationExpr();
                    long i = objectUseage(cu, expr.getNameAsString());
                    System.out.println(Restore + "\n Total usages of vairable '" + expr.getNameAsString() + "' belonging to method " + method.getNameAsString() + " is: " + i);

                    totalVaiarableUsauge.addAndGet(i);
                    total.set(totalVaiarableUsauge.get());
                }
            });

        }

        catch (Exception e)
        {
            System.out.println("Error in totalVairableAndUsageInAMethod '" +  e.getMessage());
        }


        return total.get();




    }
    public void fillObjectCreatedArray(CompilationUnit cu)
    {
        cu.findAll(MethodDeclaration.class).forEach(method -> {

            System.out.println("\nCHECKING METHOD: "
                    + method.getNameAsString());

            FeatureEnvySmell.ParameterUsage = 0;

            long totalUsage =
                    totalVairableAndUsageInAMethod(cu, method);

            System.out.println("Parameters = "
                    + method.getParameters().size());

            method.getParameters().forEach(param -> {

                String parameterName =
                        param.getNameAsString();

                System.out.println(
                        "Checking parameter: "
                                + parameterName
                );

                long usage =
                        objectUsageInMethod(
                                method,
                                parameterName
                        );

                System.out.println(
                        "Foreign usage = " + usage
                );

                FeatureEnvySmell.ParameterUsage += usage;
            });

            System.out.println(
                    "ParameterUsage = "
                            + FeatureEnvySmell.ParameterUsage
            );

            System.out.println(
                    "TotalUsage = "
                            + totalUsage
            );

            getFE(
                    FeatureEnvySmell.ParameterUsage,
                    totalUsage,
                    method.getNameAsString()
            );
        });
    }

    public void getFE(long usage,long totalUsage, String methodName)
    {

        //if (usage == 0 || totalUsage == 0) return;

        double ratio = (double) usage / totalUsage;

        if (totalUsage == 0) {
           // System.out.println("Skipping method (no usage): " + methodName);
            return;
        }

        if (ratio >= 0.5) {
            System.out.println("⚠ Feature Envy detected: Method: " + methodName );
            FeatureEnvySmell.FEMethods +=1;


        }


        }



}