package universidad.model.Strategy.Decorator;

import universidad.model.Strategy.dictadoClases.EstrategiaDictado;

public abstract class DictadoDecorator implements EstrategiaDictado {
    protected EstrategiaDictado estrategia;

    public DictadoDecorator(EstrategiaDictado estrategia) {
        this.estrategia = estrategia;
    }

    // Expone la estrategia envuelta sin depender de reflexión en la UI
    public EstrategiaDictado getEstrategiaDecorada() {
        return estrategia;
    }

    @Override
    public String dictarClases() {
        return estrategia.dictarClases();
    }
}