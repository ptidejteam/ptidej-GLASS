package glass.lattice.visitor.impl;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import glass.lattice.model.ILatticeNode;
import glass.lattice.model.impl.Attribute;
import glass.lattice.visitor.AbstractVisitor;
import glass.lattice.visitor.IVisitor;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AdhocValidationVisitor extends AbstractVisitor implements IVisitor{
	private static final Logger LOGGER = Logger.getLogger(AdhocValidationVisitor.class.getName());

	private int adhocCounter = 0;
	private Set<String> blockList;
	
	public AdhocValidationVisitor() {
		this.initBlockList();
	}
	
	@Override
	public void processNode(ILatticeNode node) {
		Set<Object> intent = node.getIntent();
		Set<Attribute> attrIntent = new HashSet<Attribute>();
		for (Object objIntent : intent) {
			Attribute attr = (Attribute) objIntent;
			attrIntent.add(attr);
		}
		for (Attribute attr : attrIntent) {
			if (!attr.isExtendedAttribute()) {
				this.validateAdHocAttribute(attrIntent, attr);
			}
		}
	}
	
	private void validateAdHocAttribute(Set<Attribute> intent, Attribute attrToValidate) {
		if (this.blockList.contains(attrToValidate.getName())) {
			attrToValidate.setAdhoc(false);
			return;
		}
		for (Attribute attr : intent) {
			if (attr.isExtendedAttribute() && attr.getName().equals(attrToValidate.getName())) {
				if (attr.isRoot()) {
					attrToValidate.setAdhoc(false);
					return;
				}
			}
		}
		attrToValidate.setAdhoc(true);
		adhocCounter++;
	}

	public int getAdhocCounter() {
		return this.adhocCounter;
	}
	
    // Reads a file containing the methods that we don't want to be considered ad-hoc
    // The file should contain one method signature per line.
	private void initBlockList() {
		try (Stream<String> lines = Files.lines(Paths.get("blocked-methods.txt"))) {
			this.blockList = lines
					.map(String::trim)
					.filter(line -> !line.isEmpty())
					.collect(Collectors.toCollection(HashSet::new));
			LOGGER.info("Blocked methods loaded: " + this.blockList.size());
		}
		catch (NoSuchFileException e) {
			LOGGER.warning("No `blocked-methods.txt` found: no methods are blocked.");
			this.blockList = new HashSet<>();
		}
		catch (IOException e) {
			throw new UncheckedIOException("Could not read `blocked-methods.txt`.", e);
		}
	}
	
}
