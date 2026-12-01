package org.delcom.ifs25007springbootcashflow.framework.view;

import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/** Dasar view yang wajib login; UI dibangun setelah pengguna terverifikasi. */
abstract class AuthenticatedView extends VerticalLayout implements BeforeEnterObserver {

    private static final long serialVersionUID = 1L;

    private final transient IUserRepository userRepository;
    private boolean built;
    protected transient User user;

    protected AuthenticatedView(IUserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        setPadding(true);
        addClassName("page");
        ViewSupport.markMain(this);
    }

    protected boolean adminOnly() {
        return false;
    }

    /** Dipanggil sekali setelah login terverifikasi. */
    protected abstract void build(BeforeEnterEvent event);

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        var current = AuthSession.currentUser(userRepository);
        if (current.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        user = current.get();
        if (adminOnly() && !user.isAdmin()) {
            event.forwardTo(FinanceView.class);
            return;
        }
        if (!built) {
            built = true;
            build(event);
        }
    }
}
