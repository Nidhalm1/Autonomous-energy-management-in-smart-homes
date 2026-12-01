package fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.events;

// Copyright Jacques Malenfant, Sorbonne Universite.
// Jacques.Malenfant@lip6.fr
//
// This software is a computer program whose purpose is to implement a mock-up
// of household energy management system.
//
// This software is governed by the CeCILL-C license under French law and
// abiding by the rules of distribution of free software.  You can use,
// modify and/ or redistribute the software under the terms of the
// CeCILL-C license as circulated by CEA, CNRS and INRIA at the following
// URL "http://www.cecill.info".
//
// As a counterpart to the access to the source code and  rights to copy,
// modify and redistribute granted by the license, users are provided only
// with a limited warranty  and the software's author,  the holder of the
// economic rights,  and the successive licensors  have only  limited
// liability.
//
// In this respect, the user's attention is drawn to the risks associated
// with loading,  using,  modifying and/or developing or reproducing the
// software by the user in light of its specific status of free software,
// that may mean  that it is complicated to manipulate,  and  that  also
// therefore means  that it is reserved for developers  and  experienced
// professionals having in-depth computer knowledge. Users are therefore
// encouraged to load and test the software's suitability as regards their
// requirements in conditions enabling the security of their systems and/or
// data to be ensured and,  more generally, to use and operate it in the
// same conditions as regards security.
//
// The fact that you are presently reading this means that you have had
// knowledge of the CeCILL-C license and that you accept its terms.

import fr.sorbonne_u.components.hem2026e1.equipments.internetBox.BoxConfigurationI;
import fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil.BoxOperationI;
import fr.sorbonne_u.devs_simulation.exceptions.NeoSim4JavaException;
import fr.sorbonne_u.devs_simulation.models.events.EventI;
import fr.sorbonne_u.devs_simulation.models.events.EventInformationI;
import fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI;
import fr.sorbonne_u.devs_simulation.models.time.Time;

// -----------------------------------------------------------------------------
/**
 * The class <code>SetModeBox</code> defines the simulation event of the mode
 * of the internet box being changed by the user; its content is a
 * {@code ModeValue} giving the new mode.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The modes are the ones of the step 1 Box: 1 = STANDBY, 2 = WIFI and
 * 3 = WIFI_AND_STORAGE (see {@code BoxConfigurationI}).
 * </p>
 *
 * <p><strong>Implementation Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code modeValue != null}
 * </pre>
 *
 * <p><strong>Invariants</strong></p>
 *
 * <pre>
 * invariant	{@code true}	// no more invariant
 * </pre>
 *
 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-12-01</p>
 *
 * @author	Nidhal
 */
public class			SetModeBox
extends		AbstractBoxEvent
{
	// -------------------------------------------------------------------------
	// Inner types and classes
	// -------------------------------------------------------------------------

	/**
	 * The class <code>ModeValue</code> represents a mode of the internet box
	 * to be passed as an {@code EventInformationI} when creating a
	 * {@code SetModeBox} event.
	 *
	 * <p><strong>Description</strong></p>
	 *
	 * <p><strong>Implementation Invariants</strong></p>
	 *
	 * <pre>
	 * invariant	{@code mode >= BoxConfigurationI.MIN_MODE && mode <= BoxConfigurationI.MAX_MODE}
	 * </pre>
	 *
	 * <p><strong>Invariants</strong></p>
	 *
	 * <pre>
	 * invariant	{@code true}	// no more invariant
	 * </pre>
	 *
	 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
	 *
	 * <p>Created on : 2026-12-01</p>
	 *
	 * @author	Nidhal
	 */
	public static class	ModeValue
	implements	EventInformationI
	{
		private static final long serialVersionUID = 1L;
		/** a mode of the internet box.										*/
		protected final int		mode;

		/**
		 * create an instance of {@code ModeValue}.
		 *
		 * <p><strong>Contract</strong></p>
		 *
		 * <pre>
		 * pre	{@code mode >= BoxConfigurationI.MIN_MODE && mode <= BoxConfigurationI.MAX_MODE}
		 * post	{@code getMode() == mode}
		 * </pre>
		 *
		 * @param mode	the mode to put in this container.
		 */
		public			ModeValue(int mode)
		{
			super();

			assert	mode >= BoxConfigurationI.MIN_MODE &&
										mode <= BoxConfigurationI.MAX_MODE :
					new NeoSim4JavaException(
							"Precondition violation: mode >= "
							+ "BoxConfigurationI.MIN_MODE && mode <= "
							+ "BoxConfigurationI.MAX_MODE");

			this.mode = mode;
		}

		/**
		 * return the mode.
		 *
		 * <p><strong>Contract</strong></p>
		 *
		 * <pre>
		 * pre	{@code true}	// no precondition.
		 * post	{@code return >= BoxConfigurationI.MIN_MODE && return <= BoxConfigurationI.MAX_MODE}
		 * </pre>
		 *
		 * @return	the mode.
		 */
		public int		getMode()	{ return this.mode; }

		/**
		 * @see java.lang.Object#toString()
		 */
		@Override
		public String	toString()
		{
			StringBuffer sb = new StringBuffer(this.getClass().getSimpleName());
			sb.append('[');
			sb.append(this.mode);
			sb.append(']');
			return sb.toString();
		}
	}

	// -------------------------------------------------------------------------
	// Constants and variables
	// -------------------------------------------------------------------------

	private static final long	serialVersionUID = 1L;
	/** the mode to be set on the internet box when the event will be
	 *  executed.															*/
	protected final ModeValue	modeValue;

	// -------------------------------------------------------------------------
	// Constructors
	// -------------------------------------------------------------------------

	/**
	 * create a {@code SetModeBox} event which content is a {@code ModeValue}.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code timeOfOccurrence != null}
	 * pre	{@code content != null && content instanceof ModeValue}
	 * post	{@code getTimeOfOccurrence().equals(timeOfOccurrence)}
	 * post	{@code getEventInformation().equals(content)}
	 * </pre>
	 *
	 * @param timeOfOccurrence	time at which the event must be executed in simulated time.
	 * @param content			the mode to be set on the internet box when the event will be executed.
	 */
	public				SetModeBox(
		Time timeOfOccurrence,
		EventInformationI content
		)
	{
		super(timeOfOccurrence, content);

		assert	content != null && content instanceof ModeValue :
				new NeoSim4JavaException(
						"Precondition violation: event content is null or"
						+ " not a ModeValue " + content);

		this.modeValue = (ModeValue) content;
	}

	// -------------------------------------------------------------------------
	// Methods
	// -------------------------------------------------------------------------

	/**
	 * @see fr.sorbonne_u.devs_simulation.es.events.ES_Event#hasPriorityOver(fr.sorbonne_u.devs_simulation.models.events.EventI)
	 */
	@Override
	public boolean		hasPriorityOver(EventI e)
	{
		// if many box events occur at the same time, the SetModeBox one will
		// be executed just after the SwitchOnBox one.
		return !(e instanceof SwitchOnBox);
	}

	/**
	 * @see fr.sorbonne_u.devs_simulation.models.events.Event#executeOn(fr.sorbonne_u.devs_simulation.models.interfaces.AtomicModelI)
	 */
	@Override
	public void			executeOn(AtomicModelI model)
	{
		assert	model instanceof BoxOperationI :
				new NeoSim4JavaException(
						"Precondition violation: model instanceof "
						+ "BoxOperationI");

		((BoxOperationI)model).setMode(this.modeValue.getMode(),
									   this.getTimeOfOccurrence());
	}
}
// -----------------------------------------------------------------------------
