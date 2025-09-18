package Config;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class AuthFilter implements Filter {
  private static final Set<String> PUBLICS = Set.of("/login","/logout","/register","/forgot");

  @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");

    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse resp= (HttpServletResponse) response;

    String ctx=req.getContextPath();            // /bt4
    String path=req.getRequestURI().substring(ctx.length()); // /admin/users ...

    boolean staticRes = path.startsWith("/assets/") || path.startsWith("/common/") || path.startsWith("/WEB-INF/");
    if (!staticRes && !PUBLICS.contains(path)) {
      HttpSession ss = req.getSession(false);
      if (ss==null || ss.getAttribute("AUTH_USER_ID")==null) {
        resp.sendRedirect(ctx + "/login");
        return;
      }
    }
    chain.doFilter(request,response);
  }
}
