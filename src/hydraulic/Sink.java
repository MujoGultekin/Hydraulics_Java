package hydraulic;

/**
 * Represents the sink, i.e. the terminal element of a system
 *
 */
public class Sink extends Element {

	/**
	 * Constructor
	 * @param name name of the sink element
	 */
	public Sink(String name) {
		super(name);
	}

	@Override
    public void connect(Element elem) {
        // Sink can't connect downstream
        //  ignore connection attempts
    }

	@Override
    public Element getOutput() {
        return null;
    }

	@Override
    public void simulate(SimulationObserver observer, double inputFlow) {
        // Sink has input flow, but no output flow
        observer.notifyFlow(getClass().getSimpleName(), getName(), inputFlow, SimulationObserver.NO_FLOW);
    }

	@Override
	public void simulate(double inFlow, SimulationObserver observer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'simulate'");
	}

	
	@Override
	public void simulate(SimulationObserver observer, double inFlow, boolean enableMaxFlowCheck) {
		if (enableMaxFlowCheck && maxFlow != -1 && inFlow > maxFlow) {
			observer.notifyFlowError("Sink", getName(), inFlow, maxFlow);
		}
		observer.notifyFlow("Sink", getName(), inFlow, SimulationObserver.NO_FLOW);
	}
}







