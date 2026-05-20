package hydraulic;

/**
 * Represents a tap that can interrupt the flow.
 * 
 * The status of the tap is defined by the method
 * {@link #setOpen(boolean) setOpen()}.
 */

public class Tap extends Element {

	private boolean open = true;

	/**
	 * Constructor
	 * @param name name of the tap element
	 */
	public Tap(String name) {
		super(name);
	}

	/**
	 * Set whether the tap is open or not. The status is used during the simulation.
	 *
	 * @param open opening status of the tap
	 */
	public void setOpen(boolean open){
		// TODO: to be implemented
		this.open = open;
	}

	public boolean isOpen() {
        return open;
    }

	@Override
    public void simulate(SimulationObserver observer, double inputFlow) {
        double outputFlow = open ? inputFlow : 0.0;

        observer.notifyFlow(getClass().getSimpleName(), getName(), inputFlow, outputFlow);

        Element out = getOutput();
        if (out != null) {
            out.simulate(observer, outputFlow);
        }
    }

	@Override
	public void simulate(double inFlow, SimulationObserver observer) {
		// TODO Auto-generated method stub
		throw new UnsupportedOperationException("Unimplemented method 'simulate'");
	}

	

	@Override
	public void simulate(SimulationObserver observer, double inFlow, boolean enableMaxFlowCheck) {
		double outFlow = open ? inFlow : 0.0;
		if (enableMaxFlowCheck && maxFlow != -1 && inFlow > maxFlow) {
			observer.notifyFlowError("Tap", getName(), inFlow, maxFlow);
		}
		observer.notifyFlow("Tap", getName(), inFlow, outFlow);
		if (output != null) {
			output.simulate(observer, outFlow, enableMaxFlowCheck);
		}
	}
	
}

