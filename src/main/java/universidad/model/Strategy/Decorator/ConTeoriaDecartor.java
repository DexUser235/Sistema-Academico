package universidad.model.Strategy.Decorator;

import universidad.model.Strategy.dictadoClases.EstrategiaDictado;

public class ConTeoriaDecartor extends DictadoDecorator {
    public ConTeoriaDecartor(EstrategiaDictado estrategia) {
        super(estrategia);
    }

    @Override
    public String dictarClases() {
        return super.dictarClases() + "\nExplicacion teorica mediante diapositivas";
    }
}
