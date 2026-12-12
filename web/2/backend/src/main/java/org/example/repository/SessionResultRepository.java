package org.example.repository;

import jakarta.servlet.http.HttpSession;
import org.example.model.Result;
import org.example.model.ResultBean;

public class SessionResultRepository implements ResultRepository {
    private static final String RESULT_BEAN_ATTRIBUTE = "resultBean";

    private final ResultBean resultBean;

    public SessionResultRepository(HttpSession session) {
        ResultBean stored = (ResultBean) session.getAttribute(RESULT_BEAN_ATTRIBUTE);
        if (stored == null) {
            stored = new ResultBean();
            session.setAttribute(RESULT_BEAN_ATTRIBUTE, stored);
        }
        resultBean = stored;
    }

    @Override
    public void save(Result result) {
        resultBean.addResult(result);
    }
}
