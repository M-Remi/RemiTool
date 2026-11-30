import com.github.javaparser.*;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.printer.DotPrinter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Main {
    static int  NoOfMethods=0;
    public static int TotalClasses = 0;
int NoOfMethodWithLongMethodSmell=0;
int NoOfMethodWithLongParaSmell=0;
    double FE,  RB;
static int a;
    public void SmellDirection(MethodDeclaration method)
    {
        //long paramter
        Long a = method.getParameters().stream().count();
        if (a >= 5)
        {
            LongParameterListSmell smell = new LongParameterListSmell(method, a);
        }

        // Long method
        String codes = method.toString();// this removes all empty lines and comments;
        long lineCount = codes.lines().count(); //- 2; // 2 for the opening and closing braces
        if (lineCount >20)
        {
            System.out.println("The Method " + method.getName() + " With LOC= " + lineCount+ " Has Long Method Code Smell");
            LongMethodSmell.NoOfMethodWithLongSmell +=1;
        }
    else
        {
            try{
                LongMethodSmell smell2 = new LongMethodSmell(method, lineCount);
            }
            catch(Exception e)
            {  System.out.println("Error at LongMethod constructor");
            }
        }
    }
    public static void main(String[] args) throws IOException {
        Main obj=new Main();

       // String filePath;
        //Scanner inputReader=new Scanner(System.in);
        //System.out.println("Enter File Directory: ");
        //filePath=inputReader.nextLine();

        if(args.length == 0)
        {
            System.out.println(
                    "Usage: java Main <repository_path>"
            );
            return;
        }

        String filePath = args[0];


        List<Path> javaFiles = new ArrayList<>();

        Files.walk(Paths.get(filePath))
                .filter(path -> Files.isRegularFile(path))
                .filter(path -> path.toString().endsWith(".java"))
                .forEach(javaFiles::add);

        // Convert List to Array
        Path[] javaArray = javaFiles.toArray(new Path[0]);
        RefuseBequest RB=new RefuseBequest(filePath);



        for (int i = 0; i < javaArray.length; i++) {
            System.out.println(javaArray[i].toAbsolutePath() + "\n");

            String fileDirectory=javaArray[i].toAbsolutePath().toString();

            File codeFile=new File(fileDirectory);
            ParserConfiguration config = new ParserConfiguration()
                    .setAttributeComments(false)
                    .setStoreTokens(true); // Optional, but useful for full location info

            JavaParser parser = new JavaParser(config);
            ParseResult<CompilationUnit> result = parser.parse(ParseStart.COMPILATION_UNIT, Providers.provider(new File(fileDirectory)));
            CompilationUnit cu = result.getResult().orElseThrow();


            // Count classes in this file
            TotalClasses += cu.findAll(ClassOrInterfaceDeclaration.class)
                    .stream()
                    .filter(c -> !c.isInterface())
                    .count();


            //handles AST diagram
            DotPrinter printer = new DotPrinter(true);
            String dotGraph = printer.output(cu);

            // Save to DOT file
            //try (FileWriter writer = new FileWriter("ast.dot-" + codeFile.getName())) {
              //  writer.write(dotGraph);
               // System.out.println("Abstarct Syntax Tree Is Saved In Directory");
            //}
            cu.findAll(MethodDeclaration.class).forEach(method -> {

                        //statistcs
                        Statistics sta=new Statistics(method);
                        NoOfMethods +=1;

                        if (method.getNameAsString().equals("main") && method.isStatic())
                        {
                            obj.SmellDirection(method);
                        }
                        else
                        {
                            obj.SmellDirection(method);

                        }

                    }
            );


            FeatureEnvySmell envy=new FeatureEnvySmell(filePath,cu, fileDirectory);




        }


        System.out.println("Total Classes = " + TotalClasses);
        System.out.println("Total Methods = " + NoOfMethods);

        //System.out.println("Long Method Count = "+ LongMethodSmell.NoOfMethodWithLongSmell);
        //System.out.println("Long Parameter Count = " + LongParameterListSmell.NoOfMethodWithSmell);
//        System.out.println("Feature Envy Count = " + FeatureEnvySmell.FEMethods);
        //System.out.println("Refused Bequest Count = " + RefuseBequest.totalRefuseBequest);

        System.out.println("LONG_METHOD=" + LongMethodSmell.NoOfMethodWithLongSmell);
        System.out.println("LONG_PARAMETER="+ LongParameterListSmell.NoOfMethodWithSmell);
        System.out.println("FEATURE_ENVY=" + FeatureEnvySmell.FEMethods);
        System.out.println("REFUSED_BEQUEST="+ RefuseBequest.totalRefuseBequest);



        Maintainability maintain=new Maintainability(NoOfMethods,LongMethodSmell.NoOfMethodWithLongSmell,LongParameterListSmell.NoOfMethodWithSmell,FeatureEnvySmell.FEMethods,RefuseBequest.totalRefuseBequest,TotalClasses);






    }

}