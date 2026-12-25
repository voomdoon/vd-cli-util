package de.voomdoon.util.cli.test;

/**
 * {@link NoOpTestProgram} with a mandatory option.
 *
 * @author André Schulz
 *
 * @since 0.2.0
 */
public class TestProgramWithMandatoryOption extends NoOpTestProgram {

	/**
	 * @since 0.2.0
	 */
	public static final String OPTION = "mandatory-option";

	/**
	 * @since 0.2.0
	 */
	@Override
	protected void initOptions() {
		addOption().longName(OPTION).hasValue("value").isMandatory().build();
	}
}
