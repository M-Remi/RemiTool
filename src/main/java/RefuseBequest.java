import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.resolution.types.ResolvedReferenceType;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class RefuseBequest
{ public static final String RED = "\033[0;31m";     // RED
    double IMUR, IFUR;
    int Field, FieldUsed;
    int NoOfSuperMethod=0;
    int NoOfOverrideMethod=0;
    static  double RBScore=0;
    static int totalRefuseBequest=0;

    public RefuseBequest(String filePath) throws IOException {

      //File codeFile=new File(filePath);
        // Setup symbol solver with source root and reflection
        CombinedTypeSolver typeSolver = new CombinedTypeSolver();
        typeSolver.add(new ReflectionTypeSolver());
        typeSolver.add(new JavaParserTypeSolver(filePath));

        JavaSymbolSolver symbolSolver = new JavaSymbolSolver(typeSolver);
        StaticJavaParser.getConfiguration().setSymbolResolver(symbolSolver);


        List<File> javaFiles = new ArrayList<>();

        Files.walk(Paths.get(filePath))
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".java"))
                .forEach(path -> javaFiles.add(path.toFile()));




        for (File codeFile : javaFiles)
        {
        // Parse Java source
        CompilationUnit cu = StaticJavaParser.parse(codeFile);

        String SuperClassName="";

        // This will loop through every class in a single file
            for (ClassOrInterfaceDeclaration entityClass :
                    cu.findAll(ClassOrInterfaceDeclaration.class)) {

                NoOfSuperMethod = 0;
                NoOfOverrideMethod = 0;
                Field = 0;
                FieldUsed = 0;

                if (!entityClass.getExtendedTypes().isEmpty()) {
                    SuperClassName = entityClass.getExtendedTypes(0).getNameAsString();
                    // Everything here handles the super class
                   // File SuperClassCodeFile = new File(codeFile.getParent(), SuperClassName + ".java" );

                    // This handles search for the super class in the directory
                    File SuperClassCodeFile = null;
                    ClassOrInterfaceDeclaration superClassDecl = null;
                    for (File f : javaFiles) {
                        if (f.getName().equals(SuperClassName + ".java")) {
                            SuperClassCodeFile = f;
                            break;
                        }
                    }


            // ✅ FIRST: check inside the SAME file for the super class.
                    for (ClassOrInterfaceDeclaration c :
                            cu.findAll(ClassOrInterfaceDeclaration.class)) {

                        if (c.getNameAsString().equals(SuperClassName)) {
                            superClassDecl = c;
                            break;
                        }
                    }

                    if (superClassDecl == null) {

                        // SECOND: fallback to search in directory for the super class
                        SuperClassCodeFile = null;

                        for (File f : javaFiles) {
                            if (f.getName().equalsIgnoreCase(SuperClassName + ".java")) {
                                SuperClassCodeFile = f;
                                break;
                            }
                        }

                        if (SuperClassCodeFile == null) {
                            System.out.println("Super Class " + SuperClassName + " Not Found");
                            continue;
                        }


                        // Parse Java source
                        CompilationUnit SuperClassCU = StaticJavaParser.parse(SuperClassCodeFile);

                        superClassDecl = SuperClassCU.findFirst(ClassOrInterfaceDeclaration.class)
                                .orElseThrow(() -> new RuntimeException("Superclass not found"));
                    }
                    Map<String, Set<String>> superMethods = new HashMap<>();

                    for (MethodDeclaration method : superClassDecl.getMethods())
                    {
                        //System.out.println("- " + method.getNameAsString());
                        NoOfSuperMethod +=1;

                        String sig = method.getParameters().stream()
                                .map(p -> p.getType().toString())
                                .collect(Collectors.joining(","));

                        superMethods
                                .computeIfAbsent(method.getNameAsString(), k -> new HashSet<>())
                                .add(sig);
                    }
                    Set<String> superFields = superClassDecl.getFields().stream()
                            .flatMap(f -> f.getVariables().stream())
                            .map(v -> v.getNameAsString())
                            .collect(Collectors.toSet());

                    Set<String> usedSuperFields = new HashSet<>();

                    entityClass.findAll(NameExpr.class).forEach(nameExpr -> {
                        String name = nameExpr.getNameAsString();
                        if (superFields.contains(name)) {
                            usedSuperFields.add(name);
                        }
                    });
                    Field=superFields.size();
                    FieldUsed=usedSuperFields.size();

                    // System.out.println("Used super field " + usedSuperFields.size());

                    for (MethodDeclaration subMethod : entityClass.getMethods())
                    {

                        String name = subMethod.getNameAsString();
                        String sig = subMethod.getParameters().stream()
                                .map(p -> p.getType().toString())
                                .collect(Collectors.joining(","));

                        if (superMethods.containsKey(name)) {
                            if (superMethods.get(name).contains(sig)) {
                                NoOfOverrideMethod +=1;

                                //       System.out.println("OVERRIDDEN METHOD: " + name + "(" + sig + ")");
                            } else {
                                //         System.out.println("OVERLOADED METHOD: " + name + "(" + sig + ")");
                            }
                        } else {
                            //       System.out.println("NEW METHOD: " + name + "(" + sig + ")");
                        }
                    }
                    calculate(entityClass.getNameAsString());
                    // System.out.println("Super Method " +NoOfSuperMethod + " override methd " + NoOfOverrideMethod );



                }

            }


        }


    }




    public void calculate(String className)
    {
        double a=NoOfOverrideMethod;
        double b=NoOfSuperMethod;

         IMUR= (b == 0) ? 0 : a / b;

         a=FieldUsed;
         b=Field;

         IFUR=(b == 0) ? 0 : a / b;


         Double RBScore= 1- ( IFUR +  IMUR)/2;
        System.out.println("RBScore is " + RBScore.toString());

        RefuseBequest.RBScore=RBScore;

        if (RBScore>0.33)
        {
            System.out.println("Refused bequest code smell detected in " + className );
            totalRefuseBequest +=1;
        }

    }
}
