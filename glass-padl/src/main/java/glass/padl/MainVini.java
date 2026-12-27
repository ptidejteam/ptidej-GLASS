package glass.padl;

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
import glass.padl.experiments.ProjectPaths;

public class MainVini
{
    public static void main( String[] args ) throws IOException {
        System.out.println("Working directory: " + System.getProperty("user.dir"));

        String projectName = "GLASS LENS";
        IProject project = new PADLProject(ProjectPaths.get("padl"));

        IRelationBuilder relationBuilder = new ExtendedRIRBuilder();
        IRelation relation = relationBuilder.buildRelationFrom(project);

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

        IVisitor purgeVisitor = new ComplexPurgeExtentsVisitor((ExtendedRIRBuilder) relationBuilder, originalToSimplified);
        lattice.acceptTopVisitor(purgeVisitor);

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
    }

}
