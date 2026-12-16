import com.prifguide.data.Waypoint;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.stream.Collectors;

/** Read the compiled waypoints, including IDs resolved by RuneLite gamevals. */
class MapSites {
    public static void main(String[] args) throws Exception {
        for (String file : args) {
            String name = Path.of(file).getFileName().toString().replace(".java", "");
            Class<?> sites = Class.forName("com.prifguide.data." + name);
            for (Field field : sites.getFields()) {
                if (field.getType() != Waypoint.class) continue;
                Waypoint w = (Waypoint) field.get(null);
                System.out.printf("%s.%s\t%d\t%d\t%d\t%s\t%s%n", name, field.getName(),
                    w.tile.getX(), w.tile.getY(), w.tile.getPlane(),
                    w.objects.stream().map(String::valueOf).collect(Collectors.joining(",")),
                    w.offshore ? "sea" : w.hasNpcs() ? "npc" : w.objects.isEmpty() ? "tile" : "object");
            }
        }
    }
}
