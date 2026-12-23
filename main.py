import sys
from pathlib import Path

from PyQt5.QtCore import QLibraryInfo

import os

os.environ.setdefault(
    "QT_PLUGIN_PATH",
    str(Path(QLibraryInfo.location(QLibraryInfo.PluginsPath))),
)
os.environ.setdefault("QTWEBENGINE_DISABLE_SANDBOX", "1")
os.environ.setdefault("QTWEBENGINE_CHROMIUM_FLAGS", "--disable-gpu")

from PyQt5.QtCore import QUrl
from PyQt5.QtWebEngineWidgets import QWebEngineView
from PyQt5.QtWidgets import (
    QAction,
    QApplication,
    QLineEdit,
    QMainWindow,
    QTabWidget,
    QToolBar,
)


class BrowserTab(QWebEngineView):
    def __init__(self, home_url):
        super().__init__()
        self.setUrl(QUrl(home_url))


class BrowserWindow(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle("PyBrowser")
        self.resize(1100, 750)
        self.home_url = "https://www.google.com"

        self.tabs = QTabWidget()
        self.tabs.setTabsClosable(True)
        self.tabs.setMovable(True)
        self.tabs.tabCloseRequested.connect(self.close_tab)
        self.tabs.currentChanged.connect(self.sync_address_bar)
        self.setCentralWidget(self.tabs)

        self.toolbar = QToolBar("Navigation")
        self.toolbar.setMovable(False)
        self.addToolBar(self.toolbar)

        back_action = QAction("Назад", self)
        back_action.triggered.connect(self.go_back)
        self.toolbar.addAction(back_action)

        forward_action = QAction("Вперед", self)
        forward_action.triggered.connect(self.go_forward)
        self.toolbar.addAction(forward_action)

        reload_action = QAction("Обновить", self)
        reload_action.triggered.connect(self.reload)
        self.toolbar.addAction(reload_action)

        home_action = QAction("Домой", self)
        home_action.triggered.connect(self.go_home)
        self.toolbar.addAction(home_action)

        new_tab_action = QAction("Новая вкладка", self)
        new_tab_action.triggered.connect(self.open_new_tab)
        self.toolbar.addAction(new_tab_action)

        self.address_bar = QLineEdit()
        self.address_bar.returnPressed.connect(self.navigate)
        self.toolbar.addWidget(self.address_bar)

        self.open_new_tab()

    def current_tab(self):
        return self.tabs.currentWidget()

    def open_new_tab(self):
        tab = BrowserTab(self.home_url)
        index = self.tabs.addTab(tab, "Новая вкладка")
        self.tabs.setCurrentIndex(index)

        tab.titleChanged.connect(lambda title: self.update_tab_title(tab, title))
        tab.urlChanged.connect(lambda url: self.update_address_bar(url))
        tab.loadStarted.connect(lambda: self.update_tab_title(tab, "Загрузка..."))

    def close_tab(self, index):
        if self.tabs.count() == 1:
            self.tabs.widget(index).setUrl(QUrl(self.home_url))
            return
        self.tabs.removeTab(index)

    def update_tab_title(self, tab, title):
        index = self.tabs.indexOf(tab)
        if index >= 0 and title:
            self.tabs.setTabText(index, title[:24])

    def update_address_bar(self, url):
        if self.tabs.currentWidget() is not None:
            self.address_bar.setText(url.toString())

    def sync_address_bar(self, index):
        tab = self.tabs.widget(index)
        if tab is not None:
            self.address_bar.setText(tab.url().toString())

    def navigate(self):
        text = self.address_bar.text().strip()
        if not text:
            return
        if "://" not in text:
            if "." in text and " " not in text:
                text = "https://" + text
            else:
                text = "https://www.google.com/search?q=" + text.replace(" ", "+")
        tab = self.current_tab()
        if tab:
            tab.setUrl(QUrl(text))

    def go_back(self):
        if self.current_tab():
            self.current_tab().back()

    def go_forward(self):
        if self.current_tab():
            self.current_tab().forward()

    def reload(self):
        if self.current_tab():
            self.current_tab().reload()

    def go_home(self):
        if self.current_tab():
            self.current_tab().setUrl(QUrl(self.home_url))


def main():
    app = QApplication(sys.argv)
    app.setApplicationName("PyBrowser")
    window = BrowserWindow()
    window.show()
    sys.exit(app.exec_())


if __name__ == "__main__":
    main()
