(function () {
    'use strict';

    angular.module('contactsApp').controller('FormController', ['ContactsApi', '$routeParams', '$location', function (ContactsApi, $routeParams, $location) {
        var vm = this;
        vm.id = $routeParams.id;
        vm.contact = { tags: [] };
        vm.tagText = '';
        vm.fieldErrors = {};
        vm.state = vm.id ? 'loading' : 'ready';

        if (vm.id) {
            ContactsApi.get(vm.id).then(function (contact) {
                vm.contact = contact;
                vm.tagText = (contact.tags || []).join(', ');
                vm.state = 'ready';
            }, function (error) {
                vm.error = error.message;
                vm.state = 'error';
            });
        }

        vm.save = function () {
            var payload = angular.extend({}, vm.contact, {
                tags: vm.tagText.split(',').map(function (tag) { return tag.trim(); }).filter(Boolean)
            });
            vm.saving = true;
            vm.fieldErrors = {};
            vm.error = null;
            var request = vm.id ? ContactsApi.update(vm.id, payload) : ContactsApi.create(payload);
            request.then(function () {
                $location.path('/');
            }, function (error) {
                vm.error = error.message;
                (error.fieldErrors || []).forEach(function (fieldError) {
                    vm.fieldErrors[fieldError.field] = fieldError.message;
                });
            })['finally'](function () {
                vm.saving = false;
            });
        };
    }]);
}());
