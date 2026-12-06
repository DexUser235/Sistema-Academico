package universidad.model.Strategy.Decorator;

import universidad.model.Strategy.dictadoClases.EstrategiaDictado;

public class ConPlanosDecorator extends DictadoDecorator {
    public ConPlanosDecorator(EstrategiaDictado estrategia) {
        super(estrategia);
    }

    @Override
    public String dictarClases() {
        return super.dictarClases() + "\nEstudio de los planos impartidos en clase";
    }
}
