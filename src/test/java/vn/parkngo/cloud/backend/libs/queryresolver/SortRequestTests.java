package vn.parkngo.cloud.backend.libs.queryresolver;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.SortOperationNotSupported;
import vn.parkngo.cloud.backend.libs.queryresolver.exceptions.SortPatternNotMatchException;

public class SortRequestTests {
    @Test
    public void testAsc() throws SortPatternNotMatchException, SortOperationNotSupported {
        Sort sort = SortRequest.resolve("age=1").toSort();
        Assertions.assertEquals(sort, Sort.by(Sort.Direction.ASC, "age"));
    }

    @Test
    public void testDesc() throws SortPatternNotMatchException, SortOperationNotSupported {
        Sort sort = SortRequest.resolve("age=-1").toSort();
        Assertions.assertEquals(sort, Sort.by(Sort.Direction.DESC, "age"));
    }
}
