package io.github.harrythecake.cakebench;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** {@code config/cakebench/plan.json}, written by bench.py: what a benchmark run does. Read with Gson. */
public final class Plan {
	public record Scene(String name, double x, double y, double z, float yaw, float pitch) {}

	public String run = "run";
	public String out = "cakebench-results";
	public String server;
	public boolean live;
	public int settleSeconds = 15;
	public int warmupSeconds = 20;
	public int measureSeconds = 60;
	public float turnDegreesPerSecond = 6;
	public boolean gpuTimers; // per-phase GPU/CPU time (GpuTimer); off for timed runs, the queries cost a little
	public boolean spark; // a spark CPU profile per scene; also a breakdown-run tool
	public int gpuTimerDepth = BenchStats.GPU_TIMER_DEPTH;
	public List<Scene> scenes = List.of();
	public Map<String, Object> notes = Map.of();

	/**
	 * Why this plan can't run, or {@code null} if it can. Gson leaves the fields above at their defaults when they
	 * are absent, but an explicit JSON {@code null} overwrites the default, so a truncated or hand-edited plan.json
	 * can carry nulls the rest of the mod doesn't expect. Scene names become file names ({@code <scene>.csv}), so
	 * they must be plain, unique file names: a name with a path separator would write outside the run folder, and
	 * two scenes with one name would overwrite each other's results.
	 */
	public String problem() {
		if (run == null || run.isBlank()) {
			return "\"run\" is missing or empty";
		}
		if (out == null || out.isBlank()) {
			return "\"out\" is missing or empty";
		}
		if (scenes == null) {
			return "\"scenes\" is null";
		}
		Set<String> names = new HashSet<>();
		for (Scene scene : scenes) {
			if (scene == null) {
				return "a scene is null";
			}
			String name = scene.name();
			if (name == null || name.isBlank() || name.contains("/") || name.contains("\\")
					|| name.equals(".") || name.equals("..")) {
				return "scene name '" + name + "' is not a plain file name";
			}
			if (!names.add(name)) {
				return "two scenes are both named '" + name + "'";
			}
		}
		return null;
	}
}
