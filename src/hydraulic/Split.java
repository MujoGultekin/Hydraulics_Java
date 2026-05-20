package hydraulic;

/**
 * Represents a split element, a.k.a. T element
 * 
 * During the simulation each downstream element will
 * receive a stream that is half the input stream of the split.
 */

public class Split extends Element {
	private String name;
	private Element[] outputs = new Element[2];

	/**
	 * Constructor
	 * @param name name of the split element
	 */
	public Split(String name) {
		super(name);
		this.name = name;
	}

	@Override
    public void connect(Element elem, int index) {
		if (index >= 0 && index < outputs.length) {
            outputs[index] = elem;
        }
        // else ignore or throw an error - depends on spec, here we just ignore
    }

	@Override
	public Element[] getOutputs() {
        return outputs;
    }

    @Override
    public void connect(Element elem) {
        // no-op or throw unsupported
        throw new UnsupportedOperationException("Use connect(elem, outputNum) for Split");
    }

    

	 @Override
    public Element getOutput() {
        return null;
    }

    // Override getName to store name properly in base class if needed

    @Override
    public String getName() {
        return name;
    }

	@Override
    public void simulate(SimulationObserver observer, double inputFlow) {
        double halfFlow = inputFlow / 2.0;

        observer.notifyFlow(getClass().getSimpleName(), getName(), inputFlow, halfFlow, halfFlow);

        if (outputs[0] != null) outputs[0].simulate(observer, halfFlow);
        if (outputs[1] != null) outputs[1].simulate(observer, halfFlow);
    }

	@Override
	public void simulate(double inFlow, SimulationObserver observer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'simulate'");
	}

	@Override
	public void simulate(SimulationObserver observer, double inFlow, boolean checkMax) {
		// TODO Auto-generated method stub
		if (checkMax && maxFlow != -1 && inFlow > maxFlow) {
			observer.notifyFlowError("Split", getName(), inFlow, maxFlow);
		}
		double outFlow = inFlow / 2;
		observer.notifyFlow("Split", getName(), inFlow, outFlow, outFlow);
		Element[] outs = getOutputs();
		if (outs[0] != null) outs[0].simulate(observer, outFlow, checkMax);
		if (outs[1] != null) outs[1].simulate(observer, outFlow, checkMax);
	}
}
	



	


