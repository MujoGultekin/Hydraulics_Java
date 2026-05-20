package hydraulic;

/**
 * Represents a source of water, i.e. the initial element for the simulation.
 *
 * Lo status of the source is defined through the method
 * {@link #setFlow(double) setFlow()}.
 */
public class Source extends Element {

	private double flow = SimulationObserver.NO_FLOW;;

	/**
	 * constructor
	 * @param name name of the source element
	 */
	public Source(String name) {
		super(name);
	}

	/**
	 * Define the flow of the source to be used during the simulation
	 *
	 * @param flow flow of the source (in cubic meters per hour)
	 */
	public void setFlow(double flow){
		// TODO: to be implemented
		this.flow = flow;
	}

	public double getFlow(){
		return flow;
	}

	@Override
    public void simulate(SimulationObserver observer, double inputFlow) {
        // Source has no input flow: inputFlow is ignored, output flow is 'flow'
        observer.notifyFlow(getClass().getSimpleName(), getName(), SimulationObserver.NO_FLOW, flow);

        // simulate downstream element with this output flow
        Element out = getOutput();
        if (out != null) {
            out.simulate(observer, flow);
        }
    }

	@Override
	public void simulate(double inFlow, SimulationObserver observer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'simulate'");
	}

	@Override
	public void simulate(SimulationObserver observer, double inFlow, boolean checkMax) {
		// TODO Auto-generated method stub
		observer.notifyFlow("Source", getName(), SimulationObserver.NO_FLOW, flow);
        if (getOutput() != null) {
            getOutput().simulate(observer, flow, checkMax);
        }
	}

	@Override
    public void setMaxFlow(double maxFlow) {
        // Do nothing per spec
    }

}



