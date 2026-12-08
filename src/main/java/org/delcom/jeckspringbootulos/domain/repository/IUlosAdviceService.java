package org.delcom.jeckspringbootulos.domain.repository;

import org.delcom.jeckspringbootulos.domain.entity.AdviceRequest;
import org.delcom.jeckspringbootulos.domain.entity.Ulos;
import org.delcom.jeckspringbootulos.domain.entity.UlosSuggestion;
import java.util.List;

public interface IUlosAdviceService {

    List<UlosSuggestion> advise(AdviceRequest request, List<Ulos> collection);
}
