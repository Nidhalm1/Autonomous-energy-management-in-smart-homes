package fr.sorbonne_u.components.hem2026e1.equipments.dehumidifier;

import fr.sorbonne_u.components.AbstractComponent;
import fr.sorbonne_u.components.cvm.AbstractCVM;

public class CVMUnitTest
extends		AbstractCVM
{
	public CVMUnitTest() throws Exception
	{
		DehumidifierUnitTester.VERBOSE = true;
		DehumidifierUnitTester.X_RELATIVE_POSITION = 0;
		DehumidifierUnitTester.Y_RELATIVE_POSITION = 0;
		Dehumidifier.VERBOSE = true;
		Dehumidifier.X_RELATIVE_POSITION = 1;
		Dehumidifier.Y_RELATIVE_POSITION = 0;
	}

	@Override
	public void deploy() throws Exception
	{
		AbstractComponent.createComponent(
				Dehumidifier.class.getCanonicalName(),
				new Object[]{});
		AbstractComponent.createComponent(
				DehumidifierUnitTester.class.getCanonicalName(),
				new Object[]{true});
		super.deploy();
	}

	public static void main(String[] args)
	{
		try {
			CVMUnitTest cvm = new CVMUnitTest();
			cvm.startStandardLifeCycle(2000L);
			Thread.sleep(10000L);
			System.exit(0);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}
}
