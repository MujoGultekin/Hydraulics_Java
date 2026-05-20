package hydraulic;

/**
 * Represents a multisplit element, an extension of the Split that allows many outputs
 * 
 * During the simulation each downstream element will
 * receive a stream that is determined by the proportions.
 */

public class Multisplit extends Split {

	private Element[] outputs;
    private double[] proportions;

	/**
	 * Constructor
	 * @param name the name of the multi-split element
	 * @param numOutput the number of outputs
	 */
	public Multisplit(String name, int numOutput) {
		super(name);
		outputs = new Element[numOutput];
		proportions = null;
	}
	
	/**
	 * Define the proportion of the output flows w.r.t. the input flow.
	 * 
	 * The sum of the proportions should be 1.0 and 
	 * the number of proportions should be equals to the number of outputs.
	 * Otherwise a check would detect an error.
	 * 
	 * @param proportions the proportions of flow for each output
	 */
	public void setProportions(double... proportions) {
        if (proportions.length != outputs.length) {
            throw new IllegalArgumentException("Number of proportions must match number of outputs");
        }
        double sum = 0.0;
        for (double p : proportions) {
            sum += p;
        }
        if (Math.abs(sum - 1.0) > 1e-6) {
            throw new IllegalArgumentException("Proportions must sum to 1.0");
        }
        this.proportions = proportions.clone();
    }

	public double[] getProportions() {
        return proportions;
    }

	@Override
    public void connect(Element elem, int index) {
        if (index < 0 || index >= outputs.length) {
            throw new IllegalArgumentException("Invalid output number");
        }
        outputs[index] = elem;
    }

	@Override
    public Element[] getOutputs() {
        return outputs.clone();
    }

	@Override
    public void simulate(SimulationObserver observer, double inputFlow) {
        double[] outFlows = new double[outputs.length];

        for (int i = 0; i < outputs.length; i++) {
            outFlows[i] = inputFlow * proportions[i];
        }

        observer.notifyFlow(getClass().getSimpleName(), getName(), inputFlow, outFlows);

        for (int i = 0; i < outputs.length; i++) {
            if (outputs[i] != null) {
                outputs[i].simulate(observer, outFlows[i]);
            }
        }
    }

	@Override
    public void simulate(SimulationObserver observer, double inFlow, boolean checkMax) {
        if (checkMax && isMaxFlowExceeded(inFlow)) {
            observer.notifyFlowError("Multisplit", getName(), inFlow, getMaxFlow());
        }

        double[] outFlows = new double[proportions.length];
        for (int i = 0; i < proportions.length; i++) {
            outFlows[i] = inFlow * proportions[i];
        }

        observer.notifyFlow("Multisplit", getName(), inFlow, outFlows);

        for (int i = 0; i < outputs.length; i++) {
            if (outputs[i] != null) {
                outputs[i].simulate(observer, outFlows[i], checkMax);
            }
        }
    }

}

