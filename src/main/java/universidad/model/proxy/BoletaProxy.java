
package universidad.model.proxy;

import universidad.model.Matricula;

public class BoletaProxy implements IBoleta {

    private final IBoleta boletaReal;

    public BoletaProxy(IBoleta boletaReal) {
        if (boletaReal == null) {
            throw new IllegalArgumentException("La boleta real no puede ser nula");
        }
        this.boletaReal = boletaReal;
    }

    @Override
    public String consultarBoleta(Usuario usuario, Matricula matricula) {

        if (usuario == null || matricula == null) {
            return "Solicitud inválida.";
        }
        return boletaReal.consultarBoleta(usuario, matricula);
    }
}
