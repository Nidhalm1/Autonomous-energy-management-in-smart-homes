package fr.sorbonne_u.components.hem2026e2.equipments.internetBox.mil;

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

import fr.sorbonne_u.devs_simulation.models.time.Time;

// -----------------------------------------------------------------------------
/**
 * The interface <code>BoxOperationI</code> declares operations that
 * simulation models must implement to have the internet box events execute on
 * them.
 *
 * <p><strong>Description</strong></p>
 *
 * <p>
 * The operations follow the step 1 internet box: the user switches it on and
 * off and changes its mode; the household energy manager suspends it (it
 * goes to mode 1, STANDBY, and remembers its mode) and resumes it (it goes
 * back to the remembered mode).
 * </p>
 *
 * <p>Based on the hair dryer and heater simulators by Jacques Malenfant.</p>
 *
 * <p>Created on : 2026-12-01</p>
 *
 * @author	Nidhal
 */
public interface		BoxOperationI
{
	/**
	 * turn on the internet box; it starts in the default mode.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code currentTime != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param currentTime	time at which the event occurs.
	 */
	public void			turnOn(Time currentTime);

	/**
	 * turn off the internet box.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code currentTime != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param currentTime	time at which the event occurs.
	 */
	public void			turnOff(Time currentTime);

	/**
	 * set the mode of the internet box; if the box is suspended, the new mode
	 * will be used when it is resumed.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code mode >= BoxConfigurationI.MIN_MODE && mode <= BoxConfigurationI.MAX_MODE}
	 * pre	{@code currentTime != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param mode			the new mode of the internet box.
	 * @param currentTime	time at which the event occurs.
	 */
	public void			setMode(int mode, Time currentTime);

	/**
	 * suspend the internet box: remember its mode and put it in mode 1
	 * (STANDBY).
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code currentTime != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param currentTime	time at which the event occurs.
	 */
	public void			suspend(Time currentTime);

	/**
	 * resume the internet box: put back the mode it had before it was
	 * suspended.
	 *
	 * <p><strong>Contract</strong></p>
	 *
	 * <pre>
	 * pre	{@code currentTime != null}
	 * post	{@code true}	// no postcondition.
	 * </pre>
	 *
	 * @param currentTime	time at which the event occurs.
	 */
	public void			resume(Time currentTime);
}
// -----------------------------------------------------------------------------
