public class Maintainability
{

    Double LongMethodRatio=0.0;
    Double LongParameterRatio=0.0;
    double FE, RB, SummationOfIntensity;
    int TotalClasses;

    public Maintainability(int NoOfMethods, int NoOfMethodWithLongSmell, int NoOfMethodWithLongParaSmell, int NoOfFE, double RBScore, int noOfCLass)
    {
        TotalClasses=noOfCLass;
        RB=RBScore;

        double a=NoOfMethodWithLongSmell;
        double b=NoOfMethods;

        if (a !=0.0)
        {
            LongMethodRatio = a / b;
        }

        a=NoOfMethodWithLongParaSmell;
        if (a !=0.0)
        {

            LongParameterRatio = a / b;
        }

      //  a=NoOfFE;
        if (NoOfFE !=0)
        {
            FE= (double) NoOfFE / (double) NoOfMethods;
        }
        System.out.println("!!!!!!!Feature Envy: " +NoOfFE);
        System.out.println("!!!!!!!Methods: " +NoOfMethods);
// I am using RB score directly not converting it to ratio
        if (RBScore !=0)
       {
         RB=RBScore/noOfCLass;
       }
        CalculateMaintainability();

    }

    public void CalculateMaintainability()
    {
        SummationOfIntensity=LongMethodRatio +LongParameterRatio +FE+RB;



        double LMR=LongMethodRatio/SummationOfIntensity;
        double LPR=LongParameterRatio/SummationOfIntensity;
        double FER=FE/SummationOfIntensity;
        double RBR=RB/SummationOfIntensity;

        System.out.println("Smell                                                     Intensity");
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Feature Envy                                             "+ FE);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Method                                              " + LongMethodRatio);
        System.out.println("-----------------------------------------------------------------------------");
        System.out.println("Refuse Bequest                                           "+ RB);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Parameter                                           " +LongParameterRatio);
        System.out.println("-------------------------------------------------------------------------------");

        System.out.println("Summation Of Intensity; " + SummationOfIntensity);

        System.out.println("Normalizing the Probabilities:");
        System.out.println("Smell                                                     Normalized value");
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Feature Envy                                             "+ FER);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Method                                              " + LMR);
        System.out.println("-----------------------------------------------------------------------------");
        System.out.println("Refuse Bequest                                           "+ RBR);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Parameter                                           " +LPR);
        System.out.println("-------------------------------------------------------------------------------");

        double entropyLM=-LMR * Math.log(LMR);
        double entropyLP=-LPR * Math.log(LPR);
        double entropyFE=-FER * Math.log(FER);
        double entropyRB=-RBR * Math.log(RBR);

        if (Double.isNaN(entropyLM))
        {  entropyLM=0; }
        if (Double.isNaN(entropyLP))
        {  entropyLP=0; }
        if (Double.isNaN(entropyFE))
        {  entropyFE=0; }
        if (Double.isNaN(entropyRB))
        {  entropyRB=0; }



        System.out.println("Entropy Of Each Smell");


        System.out.println("Smell                                                     Entropy");
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Feature Envy                                             "+ entropyFE);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Method                                              " + entropyLM);
        System.out.println("-----------------------------------------------------------------------------");
        System.out.println("Refuse Bequest                                           "+ entropyRB);
        System.out.println("-----------------------------------------------------------------------");
        System.out.println("Long Parameter                                           " +entropyLP);
        System.out.println("-------------------------------------------------------------------------------");

        double entropy= (entropyLM+entropyLP+entropyFE+entropyRB);

        double NormalizeEntropy=entropy/Math.log(4);  //1.386 is the same as log(4)


        double entropyScore =1 - NormalizeEntropy;
        double diversityPenalty=0.1 *NormalizeEntropy;


       // too sensity the curve flatten out after a certian number of small
         double intensityScore =Math.exp(-SummationOfIntensity);

        //This is less sensitive, gives more tolerance and cn accumudate more occurence of smells and MI shows massive change
       // double intensityScore =Math.max(0, 1 - SummationOfIntensity / 4.0);

//        double maintainability = 100* ((entropyScore *0.1) + (intensityScore *    0.9));

        double maintainability =100 * intensityScore * (1 - diversityPenalty);

       // double maintainability = 100* ( (intensityScore ));



        System.out.println("Entropy Score = " + entropyScore);
        System.out.println("Smell Score = " + intensityScore);



        System.out.println("LM Ratio = " + LongMethodRatio);
        System.out.println("LP Ratio = " + LongParameterRatio);
        System.out.println("FE Ratio = " + FE);
        System.out.println("RB Ratio = " + RB);
        System.out.println("SummationOfIntensity = " + SummationOfIntensity);


        System.out.println( "Total RB = " + RefuseBequest.totalRefuseBequest );

        System.out.println("Total Classes = " +TotalClasses );

        System.out.println("MAINTAINABILITY="+ maintainability);
      //  System.out.println("Maintainability Ratio: " +maintainability);


    }
}
