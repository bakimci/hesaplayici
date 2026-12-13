const CACHE_NAME = "hesaplayici-network-first-v2";
self.addEventListener("install", function(event){ self.skipWaiting(); });
self.addEventListener("activate", function(event){
  event.waitUntil(caches.keys().then(function(keys){return Promise.all(keys.filter(function(k){return k!==CACHE_NAME;}).map(function(k){return caches.delete(k);}));}).then(function(){return self.clients.claim();}));
});
self.addEventListener("fetch", function(event){
  if(event.request.method !== "GET") return;
  const url = new URL(event.request.url);
  if(url.origin !== self.location.origin) return;
  event.respondWith(
    fetch(event.request, {cache:"no-store"}).then(function(response){
      if(response && response.ok){
        const copy=response.clone();
        caches.open(CACHE_NAME).then(function(cache){cache.put(event.request,copy);});
      }
      return response;
    }).catch(function(){ return caches.match(event.request); })
  );
});