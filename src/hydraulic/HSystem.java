package hydraulic;

/**
 * Main class that acts as a container of the elements for
 * the simulation of an hydraulics system 
 * 
 */
public class HSystem {

	private Element[] elements = new Element[100];
    private int count = 0; 

// R1
	/**
	 * Adds a new element to the system
	 * 
	 * @param elem the new element to be added to the system
	 */
	public void addElement(Element elem){
		//TODO: to be implemented
		if (count < elements.length) {
            elements[count++] = elem;
        } else {
			throw new IllegalStateException("Maximum number of elements reached");
        }
	}

	/**
	 * returns the number of element currently present in the system
	 * 
	 * @return count of elements
	 */
	public int size() {
        // TODO: to be implemented
		return count;
    }

	/**
	 * returns the element added so far to the system
	 * 
	 * @return an array of elements whose length is equal to 
	 * 							the number of added elements
	 */
	public Element[] getElements(){
		//TODO: to be implemented
		Element[] result = new Element[count];
        System.arraycopy(elements, 0, result, 0, count);
        return result;
	}

// R4
	/**
	 * starts the simulation of the system
	 * 
	 * The notification about the simulations are sent
	 * to an observer object
	 * 
	 * Before starting simulation the parameters of the
	 * elements of the system must be defined
	 * 
	 * @param observer the observer receiving notifications
	 */
	public void simulate(SimulationObserver observer) {
		for (Element elem : elements) {
			if (elem instanceof Source) {
				((Source) elem).simulate(observer, SimulationObserver.NO_FLOW);
			}
		}
	}

	private void simulateElement(Element elem, double inputFlow, SimulationObserver observer) {
        if (elem == null) return;

        String type = elem.getClass().getSimpleName();
        String name = elem.getName();

        if (elem instanceof Source src) {
            double outFlow = src.getFlow();
            // Source input flow is undefined (NO_FLOW), output flow is set flow
            observer.notifyFlow(type, name, SimulationObserver.NO_FLOW, outFlow);

            // Recurse downstream with output flow as new input
            simulateElement(src.getOutput(), outFlow, observer);
            return;
        }

        if (elem instanceof Sink) {
            // Sink output flow undefined (NO_FLOW), input flow is as received
            observer.notifyFlow(type, name, inputFlow, SimulationObserver.NO_FLOW);
            return;
        }

        if (elem instanceof Tap tap) {
            double outFlow = tap.isOpen() ? inputFlow : 0.0;
            observer.notifyFlow(type, name, inputFlow, outFlow);
            simulateElement(tap.getOutput(), outFlow, observer);
            return;
        }

        if (elem instanceof Split split) {
            Element[] outs = split.getOutputs();
            double halfFlow = inputFlow / 2.0;
            // Notify with two output flows
            observer.notifyFlow(type, name, inputFlow, halfFlow, halfFlow);

            if (outs != null) {
                for (Element outElem : outs) {
                    simulateElement(outElem, halfFlow, observer);
                }
            }
            return;
        }

        // Default: element with a single output, output flow equals input flow
        observer.notifyFlow(type, name, inputFlow, inputFlow);
        simulateElement(elem.getOutput(), inputFlow, observer);
    }


// R6
	/**
	 * Deletes a previously added element 
	 * with the given name from the system
	 */
	public boolean deleteElement(String name) {
    int indexToRemove = -1;

    // Find element index by name
    for (int i = 0; i < count; i++) {
        if (elements[i].getName().equals(name)) {
            indexToRemove = i;
            break;
        }
    }
    if (indexToRemove == -1) return false;

    Element toRemove = elements[indexToRemove];

    // Check for Split/Multisplit multiple outputs connected
    if (toRemove instanceof Split) {
        Element[] outputs = ((Split)toRemove).getOutputs();
        int connectedCount = 0;
        for (Element out : outputs) {
            if (out != null) connectedCount++;
        }
        if (connectedCount > 1) return false;
    } else if (toRemove instanceof Multisplit) {
        Element[] outputs = ((Multisplit)toRemove).getOutputs();
        int connectedCount = 0;
        for (Element out : outputs) {
            if (out != null) connectedCount++;
        }
        if (connectedCount > 1) return false;
    }

    // Find upstream element connected to toRemove
    Element upstream = null;
    outer: for (int i = 0; i < count; i++) {
        Element e = elements[i];
        if (e instanceof Split) {
            Element[] outs = ((Split)e).getOutputs();
            for (int j = 0; j < outs.length; j++) {
                if (outs[j] == toRemove) {
                    upstream = e;
                    break outer;
                }
            }
        } else if (e instanceof Multisplit) {
            Element[] outs = ((Multisplit)e).getOutputs();
            for (int j = 0; j < outs.length; j++) {
                if (outs[j] == toRemove) {
                    upstream = e;
                    break outer;
                }
            }
        } else {
            if (e.getOutput() == toRemove) {
                upstream = e;
                break;
            }
        }
    }

    // Find downstream(s)
    Element[] downstreams;
    if (toRemove instanceof Split) {
        downstreams = ((Split)toRemove).getOutputs();
    } else if (toRemove instanceof Multisplit) {
        downstreams = ((Multisplit)toRemove).getOutputs();
    } else {
        downstreams = new Element[] { toRemove.getOutput() };
    }

    // Reconnect upstream to downstream
    if (upstream != null) {
        if (upstream instanceof Split) {
            Element[] outs = ((Split)upstream).getOutputs();
            for (int j = 0; j < outs.length; j++) {
                if (outs[j] == toRemove) {
                    ((Split)upstream).connect(downstreams[0], j);
                    break;
                }
            }
        } else if (upstream instanceof Multisplit) {
            Element[] outs = ((Multisplit)upstream).getOutputs();
            for (int j = 0; j < outs.length; j++) {
                if (outs[j] == toRemove) {
                    ((Multisplit)upstream).connect(downstreams[0], j);
                    break;
                }
            }
        } else {
            upstream.connect(downstreams[0]);
        }
    }

    // Remove element from array by shifting left
    for (int i = indexToRemove; i < count - 1; i++) {
        elements[i] = elements[i + 1];
    }
    elements[count - 1] = null;
    count--;

    return true;
}

// R7
	/**
	 * starts the simulation of the system; if {@code enableMaxFlowCheck} is {@code true},
	 * checks also the elements maximum flows against the input flow
	 * 
	 * If {@code enableMaxFlowCheck} is {@code false}  a normals simulation as
	 * the method {@link #simulate(SimulationObserver)} is performed
	 * 
	 * Before performing a checked simulation the max flows of the elements in thes
	 * system must be defined.
	 */
	public void simulate(SimulationObserver observer, boolean enableMaxFlowCheck) {
		for (Element e : elements) {
			if (e instanceof Source) {
				e.simulate(observer, SimulationObserver.NO_FLOW, enableMaxFlowCheck);
			}
		}
	}

	private void simulateElementWithCheck(Element e, double inputFlow, SimulationObserver observer) {
		double[] outputFlows;
		if (e instanceof Source src) {
			double outFlow = src.getFlow(); 
			outputFlows = new double[]{outFlow};
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), SimulationObserver.NO_FLOW, outFlow);
			if (outFlow > e.getMaxFlow()) {
				observer.notifyFlowError(e.getClass().getSimpleName(), e.getName(), outFlow, e.getMaxFlow());
			}
			if (src.getOutput() != null) {
				simulateElementWithCheck(src.getOutput(), outFlow, observer);
			}
		} 
		else if (e instanceof Tap tap) {
			double outFlow = tap.isOpen() ? inputFlow : 0.0;
			outputFlows = new double[]{outFlow};
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), inputFlow, outFlow);
			if (inputFlow > e.getMaxFlow()) {
				observer.notifyFlowError(e.getClass().getSimpleName(), e.getName(), inputFlow, e.getMaxFlow());
			}
			if (tap.getOutput() != null) {
				simulateElementWithCheck(tap.getOutput(), outFlow, observer);
			}
		} 
		else if (e instanceof Split split) {
			double outFlow = inputFlow / 2;
			outputFlows = new double[]{outFlow, outFlow};
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), inputFlow, outFlow, outFlow);
			if (inputFlow > e.getMaxFlow()) {
				observer.notifyFlowError(e.getClass().getSimpleName(), e.getName(), inputFlow, e.getMaxFlow());
			}
			Element[] outs = split.getOutputs();
			for (int i = 0; i < outs.length; i++) {
				if (outs[i] != null) {
					simulateElementWithCheck(outs[i], outFlow, observer);
				}
			}
		} 
		else if (e instanceof Multisplit ms) {
			double[] proportions = ms.getProportions();
			outputFlows = new double[proportions.length];
			for (int i = 0; i < proportions.length; i++) {
				outputFlows[i] = inputFlow * proportions[i];
			}
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), inputFlow, outputFlows);
			if (inputFlow > e.getMaxFlow()) {
				observer.notifyFlowError(e.getClass().getSimpleName(), e.getName(), inputFlow, e.getMaxFlow());
			}
			Element[] outs = ms.getOutputs();
			for (int i = 0; i < outs.length; i++) {
				if (outs[i] != null) {
					simulateElementWithCheck(outs[i], outputFlows[i], observer);
				}
			}
		} 
		else if (e instanceof Sink) {
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), inputFlow, SimulationObserver.NO_FLOW);
			if (inputFlow > e.getMaxFlow()) {
				observer.notifyFlowError(e.getClass().getSimpleName(), e.getName(), inputFlow, e.getMaxFlow());
			}
		} 
		else {
			observer.notifyFlow(e.getClass().getSimpleName(), e.getName(), inputFlow, SimulationObserver.NO_FLOW);
		}
	}

	

// R8
	/**
	 * creates a new builder that can be used to create a 
	 * hydraulic system through a fluent API 
	 * 
	 * @return the builder object
	 */
    public static HBuilder build() {
		return new HBuilder();
    }
}








