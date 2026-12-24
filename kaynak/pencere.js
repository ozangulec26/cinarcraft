ObjC.import('Cocoa');
ObjC.import('WebKit');
function run(argv) {
  var url = argv[0];
  var app = $.NSApplication.sharedApplication;
  app.setActivationPolicy($.NSApplicationActivationPolicyRegular);
  if (!$.CinarDelege) {
    ObjC.registerSubclass({
      name: 'CinarDelege', superclass: 'NSObject', protocols: ['NSWindowDelegate'],
      methods: { 'windowWillClose:': { types: ['void', ['id']], implementation: function (n) { $.NSApplication.sharedApplication.terminate(null); } } }
    });
  }
  var r = $.NSMakeRect(0, 0, 1280, 820);
  var stil = $.NSWindowStyleMaskTitled | $.NSWindowStyleMaskClosable | $.NSWindowStyleMaskMiniaturizable | $.NSWindowStyleMaskResizable;
  var w = $.NSWindow.alloc.initWithContentRectStyleMaskBackingDefer(r, stil, $.NSBackingStoreBuffered, false);
  w.title = 'CINARCRAFT Yerel';
  w.appearance = $.NSAppearance.appearanceNamed('NSAppearanceNameDarkAqua');
  w.minSize = $.NSMakeSize(1000, 680);
  var conf = $.WKWebViewConfiguration.alloc.init;
  try { conf.mediaTypesRequiringUserActionForPlayback = 0; } catch (e) {}
  var wv = $.WKWebView.alloc.initWithFrameConfiguration(r, conf);
  wv.autoresizingMask = $.NSViewWidthSizable | $.NSViewHeightSizable;
  w.contentView = wv;
  wv.loadRequest($.NSURLRequest.requestWithURL($.NSURL.URLWithString(url)));
  var d = $.CinarDelege.alloc.init; w.delegate = d;
  w.center; w.makeKeyAndOrderFront(null);
  app.activateIgnoringOtherApps(true);
  app.run;
}
