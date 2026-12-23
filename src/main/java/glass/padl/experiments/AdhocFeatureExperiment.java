package glass.padl.experiments;

import java.io.IOException;
import java.util.Map;

import glass.ast.IProject;
import glass.lattice.builder.ILatticeBuilder;
import glass.lattice.builder.LatticeBuilder;
import glass.lattice.metrics.IMetricCalculator;
import glass.lattice.metrics.impl.ProximityMetric;
import glass.lattice.model.ILattice;
import glass.lattice.model.ILatticeNode;
import glass.lattice.model.IRelation;
import glass.lattice.model.IRelationBuilder;
import glass.lattice.model.impl.ExtendedRIRBuilder;
import glass.lattice.visitor.impl.AdhocFeatureDetectorVisitor;
import glass.lattice.visitor.impl.AdhocValidationVisitor;
import glass.lattice.visitor.impl.ComplexPurgeExtentsVisitor;
import glass.lattice.visitor.impl.ConceptCounter;
import glass.lattice.visitor.impl.InheritanceBuilderVisitor;
import glass.lattice.visitor.impl.LatticePrinterGraphviz;
import glass.padl.ast.PADLProject;
import glass.lattice.visitor.IVisitor;

public class AdhocFeatureExperiment 
{
    public static void main( String[] args ) throws IOException
    {
    	/*
    	try {
			System.setOut(new PrintStream(new BufferedOutputStream(new FileOutputStream("output.txt"))));
		}
		catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		*/
    	
    	String projectName = "";
        IProject project = new PADLProject(ProjectPaths.get("padl"));
        
        /*5.3
        IRelationBuilder relationBuilder = new UsualRelationBuilder();
        IRelation relation = relationBuilder.buildRelationFrom(project);
        System.out.println("Built relation!");
        ILatticeBuilder latticeBuilder  = new LatticeBuilder();
        ILattice lattice = latticeBuilder.buildLattice(relation);
        System.out.println("Built lattice!");
        IVisitor inheritanceVisitor = new InheritanceBuilderVisitor();
        lattice.acceptBottomVisitor(inheritanceVisitor);
        lattice.acceptTopVisitor(inheritanceVisitor);
        System.out.println("Built inheritance lattice!");
		LatticePrettyPrinter printer = LatticePrettyPrinter.javaElementsLatticePrettyPrinter();
		lattice.acceptTopVisitor(printer);
		*/

		IRelationBuilder relationBuilder = new ExtendedRIRBuilder();
		IRelation relation = relationBuilder.buildRelationFrom(project);
		//System.out.println("Done building relation!");
		//System.out.println("Printing the relation");
		//System.out.println(relation.printString());
		
		ILatticeBuilder latticeBuilder = new LatticeBuilder();
		ILattice lattice = latticeBuilder.buildLattice(relation);
		System.out.println("Done building lattice!");
		
		System.out.println("Creating inheritance lattice");
		InheritanceBuilderVisitor inheritanceLatticeVisitor = new InheritanceBuilderVisitor(lattice);
		lattice.acceptTopVisitor(inheritanceLatticeVisitor);
		ILattice inheritanceLattice = inheritanceLatticeVisitor.getInheritanceLattice();
		Map<ILatticeNode, ILatticeNode> originalToSimplified = inheritanceLatticeVisitor.getOriginalToCloneMapping();
		
		IVisitor adhocValidation = new AdhocValidationVisitor();
		inheritanceLattice.acceptTopVisitor(adhocValidation);
		
		LatticePrinterGraphviz lpg = new LatticePrinterGraphviz("test", false);
		System.out.println("Creating visualization");
		lattice.acceptTopVisitor(lpg);
		lpg.processResults();
		System.out.println("Done!");
		
		System.out.println("Creating visualization for inheritance lattice");
		LatticePrinterGraphviz lpg2 = new LatticePrinterGraphviz("testInheritance", false);
		inheritanceLattice.acceptTopVisitor(lpg2);
		lpg2.processResults();
		System.out.println("Visualization ready!");

		//System.out.println("Using complex purge");
		IVisitor purgeVisitor = new ComplexPurgeExtentsVisitor((ExtendedRIRBuilder) relationBuilder, originalToSimplified);
		lattice.acceptTopVisitor(purgeVisitor);
		//System.out.println("Printing lattice after purging extents");
		//lattice.acceptTopVisitor(printer);
		//System.out.println("Done printing lattice!");
		
		
		// 6.2 Second, extract candidate features
		AdhocFeatureDetectorVisitor featureDetector = new AdhocFeatureDetectorVisitor(lattice, originalToSimplified);
		lattice.acceptTopVisitor(featureDetector);
		
		ILattice featureSemiLattice = featureDetector.getFeatureSemiLattice();
		IMetricCalculator metricCalculator = new ProximityMetric();
		featureSemiLattice.acceptTopVisitor(metricCalculator);
		System.out.println("Creating visualization for adhoc features");
		LatticePrinterGraphviz lpg3 = new LatticePrinterGraphviz("testFeature", true);
		featureSemiLattice.acceptTopVisitor(lpg3);
		lpg3.processResultsFeature();
		System.out.println("Visualization ready!");
		
		ConceptCounter counter = new ConceptCounter();
		featureSemiLattice.acceptTopVisitor(counter);
		System.out.println("Number of adhoc features: " + counter.getCount());
		System.out.println("Number of classes: " + project.getDefinedTypes().size());
		float ratio = ((float)counter.getCount())/project.getDefinedTypes().size();
		System.out.println("Adhoc features per classes: " + ratio);

		/*
		// 6.3 Third, print candidate feature nodes
		PrintCandidatesVisitor printCandidatesVisitor = new PrintCandidatesVisitor(
				featureDetector.getCandidateFeatureNodes());
		System.out.println("Printing candidate nodes");
		lattice.acceptTopVisitor(printCandidatesVisitor);
		System.out.println("Done printing candidate nodes!");
		*/
		
		/*
		FileOutputStream fos;
		ObjectOutputStream oos;
		try {
			fos = new FileOutputStream(filePath_test.toString()+"/"+projectName+"_"+"lattice.ltc");
			oos = new ObjectOutputStream(fos);
			oos.writeObject(printCandidatesVisitor.getNodes());
			oos.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		}catch (IOException e) {
			e.printStackTrace();
		}
		*/
		
    }
    
}
