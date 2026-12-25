package de.voomdoon.util.cli;

import java.util.HashMap;
import java.util.Map;

import de.voomdoon.util.cli.args.Arguments.BypassOptionDetection;
import de.voomdoon.util.cli.args.exception.argument.MissingCliArgumentException;
import de.voomdoon.util.cli.args.exception.option.CliOptionException;

/**
 * DOCME add JavaDoc for
 *
 * @author André Schulz
 *
 * @since 0.1.0
 */
public abstract class MainBase extends Program {

	/**
	 * Creates a main program supporting subprograms.
	 */
	protected MainBase() {
	}

	/**
	 * @since 0.1.0
	 */
	private class MainBaseHelpSupplier implements HelpGenerator {

		/**
		 * @since 0.1.0
		 */
		private HelpGenerator parent;

		/**
		 * DOCME add JavaDoc for constructor HelpSupplier
		 * 
		 * @param parent
		 * @since 0.1.0
		 */
		public MainBaseHelpSupplier(HelpGenerator parent) {
			this.parent = parent;
		}

		/**
		 * @since 0.1.0
		 */
		@Override
		public String getFull() {
			StringBuilder sb = new StringBuilder();
			sb.append(parent.getFull());
			// TODO improve order (add footer)

			sb.append("\n\nsub-mains:");

			subMains.entrySet().stream().sorted((e1, e2) -> e1.getKey().compareTo(e2.getKey())).forEach(entry -> {
				sb.append("\n    • ").append(entry.getKey());// TODO other info
			});

			return sb.toString();
		}
	}

	/**
	 * @since 0.1.0
	 */
	private Map<String, Class<? extends Program>> subMains;

	/**
	 * @since 0.1.0
	 */
	@Override
	protected HelpGenerator getHelpGenerator() {
		return new MainBaseHelpSupplier(super.getHelpGenerator());
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	protected void init(String[] args) throws CliOptionException {
		super.init(args);

		initSubMains();
	}

	/**
	 * Arguments following the sub-main belong to the sub program, including the help option.
	 *
	 * @since 0.2.0
	 */
	@Override
	BypassOptionDetection getHelpOptionDetection() {
		return BypassOptionDetection.LEADING;
	}

	/**
	 * @since 0.1.0
	 */
	@Override
	protected void initOptions() {
		// nothing to do
	}

	/**
	 * Registers a subprogram.
	 * 
	 * @param key
	 *            subprogram key as {@link String}
	 * @param clazz
	 *            subprogram {@link Class}
	 * @since 0.1.0
	 */
	protected void registerSubMain(String key, Class<? extends Program> clazz) {
		subMains.put(key, clazz);
	}

	/**
	 * DOCME add JavaDoc for method registerSubMains
	 * 
	 * @since 0.1.0
	 */
	protected abstract void registerSubMains();

	/**
	 * DOCME add JavaDoc for method run
	 * 
	 * @since 0.1.0
	 */
	@Override
	protected void run() {
		String subMain;

		try {
			subMain = pollArg("sub-main");
		} catch (MissingCliArgumentException e) {
			System.err.println("Missing argument 'sub-main'!");
			printHelp();
			return;
		}

		Class<? extends Program> clazz = subMains.get(subMain);

		if (clazz == null) {
			throw new ProgramRunException("Failed to find sub-main for '" + subMain + "!", getHelpString());
		}

		ProgramRunner.run(clazz, getArguments().pollAllArgs().toArray(new String[0]));
	}

	/**
	 * DOCME add JavaDoc for method getHelpString
	 * 
	 * @return
	 * @since 0.1.0
	 */
	private String getHelpString() {
		StringBuilder sb = new StringBuilder();
		sb.append("sub-mains:");
		subMains.entrySet().stream().sorted((e1, e2) -> e1.getKey().compareToIgnoreCase(e2.getKey()))
				.forEach(e -> sb.append("\n• ").append(e.getKey()));
		// TODO add description of sub-main

		return sb.toString();
	}

	/**
	 * @since 0.1.0
	 */
	private void initSubMains() {
		subMains = new HashMap<>();
		registerSubMains();
		subMains = Map.copyOf(subMains);
	}

	/**
	 * @since 0.1.0
	 */
	private void printHelp() {
		println(getName());
		println(getHelpString());
	}

	/**
	 * @param message
	 * @since 0.1.0
	 */
	private void println(String message) {
		System.out.println(message);
	}
}
