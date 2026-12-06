package universidad.model;

public class Alumno {
    private String nombre;
    private Area especialidad;
    private byte ciclo;
    private String id;

    public Alumno(String id, String nombre, Area especialidad, byte ciclo) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.ciclo = ciclo;
    }

    public String getNombre() {
        return nombre;
    }

    public Area getEspecialidad() {
        return especialidad;
    }

    public byte getCiclo() {
        return ciclo;
    }

    public String getId() {
        return id;
    }

    public String consultarEstado(){
        return String.format("""
                Alumno: %s - %s - %d
                """, nombre, especialidad, ciclo);
    }
}
